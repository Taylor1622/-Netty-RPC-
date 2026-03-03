package server.detection;

import domain.RPCRequest;
import domain.RPCResponse;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import server.v2.ServiceProvider;

import java.lang.reflect.Method;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// 这段 NettyRPCServerHandler代码是一个典型的 Netty RPC 服务端处理器，主要作用是接收 RPCRequest，通过反射调用服务方法，然后返回 RPCResponse。
// 继承自 Netty 的 SimpleChannelInboundHandler<T>（功能：接收 RPC 请求并处理），泛型为 RPCRequest：
// -入站消息类型固定为 RPCRequest，Netty 会自动调用 channelRead0 处理该类型消息。
// -自动释放 ByteBuf（如果是 ByteBuf 类型），这里是对象，所以不用担心内存泄漏。
public class NettyRPCServerHandler extends SimpleChannelInboundHandler<RPCRequest> {

    // 用于根据接口名获取服务实现对象。
    private final ServiceProvider serviceProvider;

    // 业务线程池，用于处理 RPC 调用。|| 优点：避免阻塞 Netty 的 IO 线程，提高吞吐量。|| 线程数固定 16，可以根据实际 CPU 核心数调整。
    private static final ExecutorService BUSINESS_POOL =
            Executors.newFixedThreadPool(16);

    // 注入服务提供者，Handler 可以通过它查找具体服务实现。
    public NettyRPCServerHandler(ServiceProvider serviceProvider) {
        this.serviceProvider = serviceProvider;
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, RPCRequest request) throws Exception {

        BUSINESS_POOL.submit(() -> {
            Object result = null;
            String error = null;

            try {
                // 获取服务对象
                Object service = serviceProvider.getService(request.getInterfaceName());
                if (service == null) {
                    throw new RuntimeException("Service not found: " + request.getInterfaceName());
                }

                // 调用方法
                Method method = service.getClass().getMethod(request.getMethodName(), request.getParamTypes());
                result = method.invoke(service, request.getParams());

            } catch (Exception e) {
                error = e.getCause() != null ? e.getCause().getMessage() : e.getMessage();
                e.printStackTrace();
            }

            // 包装 RPCResponse
            RPCResponse response;
            if (error != null) {
                response = RPCResponse.fail(request.getRequestId(), error);
            } else {
                // 确保基本类型 boolean/int 返回不会为 null
                if (result == null) {
                    Method method;
                    try {
                        Object service = serviceProvider.getService(request.getInterfaceName());
                        method = service.getClass().getMethod(request.getMethodName(), request.getParamTypes());
                        Class<?> returnType = method.getReturnType();
                        if (returnType == boolean.class) {
                            result = false;
                        } else if (returnType == int.class) {
                            result = 0;
                        } else if (returnType == long.class) {
                            result = 0L;
                        } else if (returnType == double.class) {
                            result = 0.0;
                        }
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                }
                response = RPCResponse.success(request.getRequestId(), result);
            }

            ctx.writeAndFlush(response);
        });
    }
}