package test.RPCTelecommunications;

public class HelloServiceImpl implements HelloService {

    @Override
    public String hello(String name) {
        System.out.println("收到客户端请求: " + name);
        return "Hello " + name;
    }
}
