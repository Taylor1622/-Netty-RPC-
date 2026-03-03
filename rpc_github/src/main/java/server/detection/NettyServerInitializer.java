package server.detection;

import util.json.JsonDecoder;
import util.json.JsonEncoder;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.codec.LengthFieldBasedFrameDecoder;
import io.netty.handler.codec.LengthFieldPrepender;
import server.v2.ServiceProvider;

public class NettyServerInitializer extends ChannelInitializer<SocketChannel> {

    private final ServiceProvider serviceProvider;

    public NettyServerInitializer(ServiceProvider serviceProvider) {
        this.serviceProvider = serviceProvider;
    }

    @Override
    protected void initChannel(SocketChannel ch) {
        System.out.println("SocketChannel 初始化，通道ID：" + ch.id());
        // ChannelPipeline 是一个「双向链表」，入站处理器（如 Decoder）和出站处理器（如 Encoder）的执行顺序完全不同：
        // 入站（接收数据）	LengthFieldBasedFrameDecoder → JsonDecoder → NettyRPCServerHandler
        // 出站（发送数据）	NettyRPCServerHandler → JsonEncoder → LengthFieldPrepender
        ChannelPipeline pipeline = ch.pipeline();

        // 1. 添加长度字段解码器（入站）
        pipeline.addLast(new LengthFieldBasedFrameDecoder(
                10 * 1024 * 1024,
                0,
                4,
                0,
                4));

        // 2. 添加长度字段编码器（出站）
        pipeline.addLast(new LengthFieldPrepender(4));

        // 3. 添加JSON解码器（入站）
        pipeline.addLast(new JsonDecoder());
        // 4. 添加JSON编码器（出站）
        pipeline.addLast(new JsonEncoder());

        // 5. 添加业务处理器（入站+出站）
        pipeline.addLast(new NettyRPCServerHandler(serviceProvider));
    }
}
