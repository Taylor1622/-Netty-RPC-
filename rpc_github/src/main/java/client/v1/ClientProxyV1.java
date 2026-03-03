package client.v1;

import domain.RPCRequest0;
import domain.RPCResponse0;
import lombok.AllArgsConstructor;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

// v1.0 :
// 更新4： 客户端根据不同的Service进行动态代理：
//
// 代理对象增强的公共行为：把不同的Service方法封装成统一的Request对象格式，并且建立与Server的通信

// 2.动态代理封装request对象
@AllArgsConstructor
public class ClientProxyV1 implements InvocationHandler {
    // 传入参数Service接口的class对象，反射封装成一个request
    private String host;
    private int port;


    // jdk 动态代理， 每一次代理对象调用方法，会经过此方法增强（反射获取request对象，socket发送至客户端）
    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        // request的构建，使用了lombok中的builder，代码简洁
        RPCRequest0 request = RPCRequest0.builder().interfaceName(method.getDeclaringClass().getName())
                .methodName(method.getName())
                .params(args).paramsTypes(method.getParameterTypes()).build();
        // 数据传输
        RPCResponse0 response = IOClient.sendRequest(host, port, request);
        //System.out.println(response);
        return response.getData();
    }
    public <T>T getProxy(Class<T> clazz){
        Object o = Proxy.newProxyInstance(clazz.getClassLoader(), new Class[]{clazz}, this);
        return (T)o;
    }
}
