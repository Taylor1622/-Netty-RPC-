package client.detection;

import domain.RPCRequest;
import domain.RPCResponse;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioSocketChannel;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

// 基于 Netty 的异步 RPC 客户端，核心功能是：发送 RPCRequest，接收服务端返回的 RPCResponse，并支持异步等待。
/**
 * 【与服务端交互流程】
 * -客户端调用 sendRequest(request)。
 * -requestId 与 CompletableFuture 存入 pendingRequests。
 * -channel.writeAndFlush(request) 发送请求。
 * -服务端接收 → NettyRPCServerHandler 处理 → ctx.writeAndFlush(response) 返回。
 * -客户端 handler 收到 RPCResponse → 调用 completeResponse(response)。
 * -对应的 CompletableFuture 被完成，sendRequest 获取结果返回。
 */
public class NettyRPCClient {

    // channel：Netty 客户端通道，用于发送请求。
    private Channel channel;
    // pendingRequests：存储所有未完成的请求 | Key = requestId，Value = CompletableFuture<RPCResponse> | 使用 ConcurrentHashMap 保证线程安全。
    // 这样服务端返回的响应可以通过请求 ID 精确匹配。
    private final Map<String, CompletableFuture<RPCResponse>> pendingRequests = new ConcurrentHashMap<>();

    // 构造方法：建立连接
    public NettyRPCClient(String host, int port) throws InterruptedException {

        // 创建 NioEventLoopGroup（事件循环组/“线程池”） → 处理 IO 事件。
        NioEventLoopGroup group = new NioEventLoopGroup();

        // 创建 Bootstrap → 客户端启动器。
        Bootstrap bootstrap = new Bootstrap();

        // 配置启动器：装配（1）线程池；（2）通道（指定通道类型为 NioSocketChannel）；（3）处理器/初始化器。
        // -在初始化器里会添加 JsonEncoder、JsonDecoder、客户端处理器等。
        bootstrap.group(group)
                .channel(NioSocketChannel.class)
                .handler(new NettyClientInitializer(this));

        // 连接到服务器 (connect(host, port).sync())。sync() 阻塞等待连接完成。
        ChannelFuture future = bootstrap.connect(host, port).sync();
        // 获取 channel，用于发送请求。
        channel = future.channel();
    }

    // 发送请求
    public Object sendRequest(RPCRequest request) throws Exception {
        // 创建一个 CompletableFuture → 用于等待服务端返回结果。
        CompletableFuture<RPCResponse> future = new CompletableFuture<>();
        // 把 future 放入 pendingRequests，Key = requestId。
        pendingRequests.put(request.getRequestId(), future);
        // 使用 channel.writeAndFlush(request) 发送请求到服务端。
        channel.writeAndFlush(request);
        // 阻塞等待 future.get() → 获取 RPC 响应。
        RPCResponse response = future.get(); // 可改成异步

        return response.getData();
    }

    // 完成响应（由客户端 Handler 调用）
    public void completeResponse(RPCResponse response) {
        /**
         * 服务端返回响应后，客户端 handler 会调用此方法。
         * 根据 requestId 从 pendingRequests 中取出对应 CompletableFuture。
         * 调用 future.complete(response) → 通知等待的线程/异步任务完成。
         * 使用 remove 可以防止内存泄漏。
         */
        CompletableFuture<RPCResponse> future =
                pendingRequests.remove(response.getRequestId());

        if (future != null) {
            future.complete(response);
        }
    }
}
