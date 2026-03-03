package client.detection;

import domain.RPCResponse;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;

public class NettyRPCClientHandler extends SimpleChannelInboundHandler<RPCResponse> {

    private final NettyRPCClient client;

    public NettyRPCClientHandler(NettyRPCClient client) {
        this.client = client;
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, RPCResponse response) {
        client.completeResponse(response);
    }
}

