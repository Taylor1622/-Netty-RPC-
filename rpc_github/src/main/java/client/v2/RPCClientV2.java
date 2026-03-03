package client.v2;

import client.v1.ClientProxyV1;
import domain.Blog;
import domain.User;
import service.BlogService;
import service.UserService;

public class RPCClientV2 {
    public static void main(String[] args) {
        ClientProxyV1 rpcClientProxyV1 = new ClientProxyV1("127.0.0.1", 8899);
        UserService proxy = rpcClientProxyV1.getProxy(UserService.class);
        BlogService blogService = rpcClientProxyV1.getProxy(BlogService.class);

        // 服务的方法1
        User userByUserId = proxy.getUserByUserId(10);
        System.out.println("从服务端得到的user为：" + userByUserId);
        // 服务的方法2
        User user = User.builder().userName("张三").id(100).sex(true).build();
        Integer integer = proxy.insertUserId(user);
        // 客户中添加新的测试用例
        System.out.println("向服务端插入数据："+integer);
        Blog blogById = blogService.getBlogById(10000);
        System.out.println("从服务端得到的blog为：" + blogById);
    }
}
