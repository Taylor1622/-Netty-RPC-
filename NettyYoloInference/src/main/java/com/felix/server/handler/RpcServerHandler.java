package com.felix.server.handler;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import com.felix.common.protocol.RpcMessage;
import com.felix.common.model.RpcRequest;
import com.felix.common.model.RpcResponse;
import com.felix.server.dispatcher.RpcDispatcher;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class RpcServerHandler extends SimpleChannelInboundHandler<RpcMessage> {

    // 线程池初始化（业务线程池）
    private static final ExecutorService bizPool = Executors.newFixedThreadPool(8);

    // 触发时机：当 RpcDecoder 解析出一个完整的 RpcMessage 后，Netty 会自动调用该方法，并传入解析后的对象。
    @Override
    protected void channelRead0(ChannelHandlerContext ctx, RpcMessage msg) throws Exception {

        bizPool.submit(() -> {
            RpcResponse response = new RpcResponse();
            response.setRequestId(msg.getRequestId());

            try {
                RpcRequest request = (RpcRequest) msg.getData();
                Object result = RpcDispatcher.dispatch(request);
                response.setResult(result);
                response.setSuccess(true);
            } catch (Exception e) {
                response.setSuccess(false);
                response.setError(e.getMessage());
            }

            RpcMessage respMsg = new RpcMessage();
            respMsg.setMagic(msg.getMagic());
            respMsg.setVersion(msg.getVersion());
            respMsg.setMessageType((byte) 1); // RESPONSE
            respMsg.setRequestId(msg.getRequestId());
            respMsg.setDataType(RpcResponse.class.getName());
            respMsg.setData(response);

            ctx.writeAndFlush(respMsg);
        });
    }
}
