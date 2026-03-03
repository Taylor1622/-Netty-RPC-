package server.detection;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelFuture;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import server.v2.ServiceProvider;

public class NettyRPCServer {

    private final ServiceProvider serviceProvider;
    private NioEventLoopGroup bossGroup;
    private NioEventLoopGroup workerGroup;

    public NettyRPCServer(ServiceProvider serviceProvider) {
        this.serviceProvider = serviceProvider;
    }

    public void start(int port) throws InterruptedException {

        bossGroup = new NioEventLoopGroup(1);
        workerGroup = new NioEventLoopGroup();
        System.out.print("Netty服务端bossGroup、workerGroup事件循环组成功创建...");

        ServerBootstrap bootstrap = new ServerBootstrap();
        System.out.println("Netty服务端启动引导类成功创建...");

        bootstrap.group(bossGroup, workerGroup)
                .channel(NioServerSocketChannel.class)
                .childHandler(new NettyServerInitializer(serviceProvider));

        ChannelFuture future = bootstrap.bind(port).sync();
        System.out.println("RPC Server started at port " + port);

        future.channel().closeFuture().sync();
    }

    public void stop() {
        bossGroup.shutdownGracefully();
        workerGroup.shutdownGracefully();
    }
}
