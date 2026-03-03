package server.detection;

import ai.onnxruntime.OrtException;
import server.v2.ServiceProvider;
import server.detection.NettyRPCServer;
import service.IntrusionDetectionService;
import service.impl.IntrusionDetectionServiceImpl;

/**
 * 入侵检测服务端启动类
 * 多模型ONNX推理 + Netty RPC
 */
public class IntrusionDetectionServer {
    public static void main(String[] args) {
        try {
            // 1. 初始化入侵检测服务
            IntrusionDetectionService intrusionDetectionService = new IntrusionDetectionServiceImpl();

            // 2. 注册服务到 ServiceProvider
            ServiceProvider serviceProvider = new ServiceProvider();
            serviceProvider.provideServiceInterface(intrusionDetectionService);

            // 3. 启动 Netty RPC 服务器
            NettyRPCServer rpcServer = new NettyRPCServer(serviceProvider);

            System.out.println("=== 入侵检测RPC服务端启动 ===");
            System.out.println("服务地址: 127.0.0.1:8899");
            System.out.println("提供服务: IntrusionDetectionService");
            System.out.println("模型状态: " + intrusionDetectionService.getModelStatus());
            System.out.println("==============================");

            rpcServer.start(8899);

        } catch (OrtException e) {
            System.err.println("ONNX 模型初始化失败: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("服务端启动失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}