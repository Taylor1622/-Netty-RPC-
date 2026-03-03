package server.v2;

import java.util.HashMap;
import java.util.Map;
// v2.0 :
// 背景知识
// -代码解耦
// -线程池
// 本节问题：
// 如果一个服务端要提供多个服务的接口， 例如新增一个BlogService，怎么处理?

// 更新3： 服务暴露类，这里回到了更新1（即server.v2下的TestServerV2.java），我们发现服务接口名是我们直接手写的，这里其实可以利用class对象自动得到
/**
 * 之前这里使用Map简单实现的
 * 存放服务接口名与服务端对应的实现类
 * 服务启动时要暴露其相关的实现类
 * 根据request中的interface调用服务端中相关实现类
 */
public class ServiceProvider {
    /**
     * 一个实现类可能实现多个接口
     */
    private Map<String, Object> interfaceProvider;

    public ServiceProvider(){
        this.interfaceProvider = new HashMap<>();
    }

    public void provideServiceInterface(Object service){
        String serviceName = service.getClass().getName();
        Class<?>[] interfaces = service.getClass().getInterfaces();

        for(Class clazz : interfaces){
            interfaceProvider.put(clazz.getName(),service);
        }

    }

    public Object getService(String interfaceName){
        return interfaceProvider.get(interfaceName);
    }

    // 添加获取内部Map的方法
    public Map<String, Object> getInterfaceProvider() {
        return interfaceProvider;
    }
}
