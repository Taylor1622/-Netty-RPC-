package test.RPCTelecommunications;

import server.detection.NettyRPCServer;
import server.v2.ServiceProvider;

public class ServerMain {

    public static void main(String[] args) throws Exception {

        ServiceProvider provider = new ServiceProvider();
        provider.provideServiceInterface(new HelloServiceImpl());

        NettyRPCServer server = new NettyRPCServer(provider);
        server.start(8899);
    }
}
