package client.detection;

import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.codec.LengthFieldBasedFrameDecoder;
import io.netty.handler.codec.LengthFieldPrepender;
import util.json.JsonDecoder;
import util.json.JsonEncoder;

public class NettyClientInitializer extends ChannelInitializer<SocketChannel> {

    private final NettyRPCClient client;

    public NettyClientInitializer(NettyRPCClient client) {
        this.client = client;
    }

    @Override
    protected void initChannel(SocketChannel ch) {

        ChannelPipeline pipeline = ch.pipeline();

        pipeline.addLast(new LengthFieldBasedFrameDecoder(
                10 * 1024 * 1024,
                0,
                4,
                0,
                4));

        pipeline.addLast(new LengthFieldPrepender(4));

        pipeline.addLast(new JsonDecoder());
        pipeline.addLast(new JsonEncoder());

        pipeline.addLast(new NettyRPCClientHandler(client));
    }
}
