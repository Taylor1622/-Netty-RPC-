package server.v2;

// v2.0 :
// 背景知识
// -代码解耦
// -线程池
// 本节问题：
// 如果一个服务端要提供多个服务的接口， 例如新增一个BlogService，怎么处理?

// 更新2： 服务端代码重构
// 抽象RPCServer，开放封闭原则
// 把RPCServer抽象成接口，以后的服务端实现这个接口即可
public interface RPCServerV2 {
    void start(int port);
    void stop();
}
