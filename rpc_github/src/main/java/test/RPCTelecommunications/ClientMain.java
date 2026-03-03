package test.RPCTelecommunications;

import client.detection.ClientProxy;
import client.detection.NettyRPCClient;

public class ClientMain {

    public static void main(String[] args) throws Exception {

        NettyRPCClient client = new NettyRPCClient("127.0.0.1", 8899);
        ClientProxy proxy = new ClientProxy(client);

        HelloService helloService = proxy.getProxy(HelloService.class);

        String result = helloService.hello("ZhangSan");

        System.out.println("返回结果: " + result);
    }
}
