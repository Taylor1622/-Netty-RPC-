package server.implV2;

import server.v2.RPCServerV2;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Map;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

// v2.0 :
// 背景知识
// -代码解耦
// -线程池
// 本节问题：
// 如果一个服务端要提供多个服务的接口， 例如新增一个BlogService，怎么处理?

// 更新2： 服务端代码重构
// 为了加强性能，我们还提供了线程池版的实现
public class ThreadPoolRPCRPCServer implements RPCServerV2 {
    private final ThreadPoolExecutor threadPool;
    private Map<String, Object> serviceProvide;

    public ThreadPoolRPCRPCServer(Map<String, Object> serviceProvide){
        /**
         * (一)[线程池参数]
         * corePoolSize: 线程池核心线程数 (核心线程数 = CPU 核心数)
         * maximumPoolSize: 线程池最大线程数 (当核心线程满了 + 队列满了 → 才会创建新线程, 最多创建到 1000 个线程)
         * keepAliveTime: 线程空闲时间(超过 corePoolSize 的线程, 空闲 60 秒后会被销毁)
         * unit: 线程空闲时间单位
         * workQueue: 线程队列, 存放任务的队列, 默认使用 ArrayBlockingQueue(任务队列容量 100。当核心线程都在工作时, 新任务先进入队列, 队列最多存 100 个任务)
         *
         * (二)[线程池工作流程:(假设corePoolSize = 8， maximumPoolSize = 1000， queue = 100)]
         * (1) 情况1：来第1~8个任务
         * 直接创建核心线程执行。
         * (2) 情况2：来第9~108个任务
         * 核心线程满了（8个）→ 进入队列(队列最多放100个)
         * (3) 情况3：来第109个任务
         * 队列满了→ 开始创建非核心线程 (直到：线程总数达到 1000)
         * (4) 情况4：超过1000线程 + 队列满
         * 会触发：👉 拒绝策略
         * 但你这里没有写拒绝策略，默认是：AbortPolicy, 会抛出：RejectedExecutionException
         */
        threadPool = new ThreadPoolExecutor(Runtime.getRuntime().availableProcessors(),
                1000, 60, TimeUnit.SECONDS, new ArrayBlockingQueue<>(100));
        this.serviceProvide = serviceProvide;
    }
    public ThreadPoolRPCRPCServer(Map<String, Object> serviceProvide, int corePoolSize,
                                  int maximumPoolSize,
                                  long keepAliveTime,
                                  TimeUnit unit,
                                  BlockingQueue<Runnable> workQueue){

        threadPool = new ThreadPoolExecutor(corePoolSize, maximumPoolSize, keepAliveTime, unit, workQueue);
        this.serviceProvide = serviceProvide;
    }
    @Override
    public void start(int port) {
        System.out.println("服务端启动了");
        try {
            ServerSocket serverSocket = new ServerSocket(port);
            while(true){
                Socket socket = serverSocket.accept();
                threadPool.execute(new WorkThread(socket,serviceProvide));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void stop() {
    }
}
