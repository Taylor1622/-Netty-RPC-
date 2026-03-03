package server.v2;

import server.implV2.SimpleRPCRPCServer;
import service.BlogService;
import service.UserService;
import service.impl.BlogServiceImpl;
import service.impl.UserServiceImpl;

import java.util.HashMap;
import java.util.Map;

// v2.0 :
// 背景知识
// -代码解耦
// -线程池
// 本节问题：
// 如果一个服务端要提供多个服务的接口， 例如新增一个BlogService，怎么处理?
// 更新1： HashMap<String, Object> 添加多个服务的实现类
public class TestServerV2 {
    public static void main(String[] args) {
        UserService userService = new UserServiceImpl();
        BlogService blogService = new BlogServiceImpl();

//      Map<String, Object> serviceProvide = new HashMap<>();
//      // 暴露两个服务接口， 即在RPCServer中加一个HashMap
//      serviceProvide.put("service.UserService",userService);
//      serviceProvide.put("service.BlogService",blogService);
        ServiceProvider serviceProvider = new ServiceProvider();
        serviceProvider.provideServiceInterface(userService);
        serviceProvider.provideServiceInterface(blogService);

        RPCServerV2 RPCServer = new SimpleRPCRPCServer(serviceProvider.getInterfaceProvider());
        RPCServer.start(8899);
    }
}
// 这里先不去讨论实现其中的细节，因为这里还应该进行优化，我们先去把服务端代码松耦合，再回过来讨论
