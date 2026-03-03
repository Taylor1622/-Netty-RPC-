package client.v1;

import domain.User;
import service.UserService;

public class RPCClientV1 {
    public static void main(String[] args) {

        ClientProxyV1 clientProxyv1 = new ClientProxyV1("127.0.0.1", 8899);
        UserService proxy = clientProxyv1.getProxy(UserService.class);

        // 服务的方法1
        User userByUserId = proxy.getUserByUserId(10);
        System.out.println("从服务端得到的user为：" + userByUserId);
        // 服务的方法2
        User user = User.builder().userName("张三").id(100).sex(true).build();
        Integer integer = proxy.insertUserId(user);
        System.out.println("向服务端插入数据："+integer);


    }
}
