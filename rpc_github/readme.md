# 入侵检测RPC系统

基于Java RPC框架的分布式入侵检测系统，使用YOLO+DeepSORT模型实现实时入侵检测。

## 系统架构

### 服务端组件
- **NettyRPCServer**: 基于Netty的高性能RPC服务器
- **IntrusionDetectionServiceImpl**: 入侵检测服务实现
- **OnnxModelManager**: ONNX模型管理器
- **VideoProcessor**: 视频处理工具类

### 客户端组件
- **NettyRPCClient**: Netty RPC客户端
- **ClientProxyV3**: 动态代理客户端
- **IntrusionDetectionClient**: 入侵检测客户端测试类

### 数据传输对象
- **VideoData**: 视频帧数据传输对象
- **DetectionResult**: 检测结果对象
- **IntrusionTarget**: 入侵目标对象

## 功能特性

1. **多模型支持**: 支持部署多个ONNX模型
2. **实时检测**: 基于YOLO的目标检测和DeepSORT的目标跟踪
3. **区域检测**: 可配置多个入侵检测区域
4. **连续跟踪**: 对入侵目标进行连续性跟踪
5. **可视化标注**: 在视频帧上绘制检测框和标签

## 快速开始

### 1. 准备模型文件
将YOLO和DeepSORT的ONNX模型文件放置在`models/`目录下：
- `models/yolov5s.onnx` (YOLOv5模型)
- `models/deepsort.onnx` (DeepSORT模型)

### 2. 启动服务端
bash:
cd src/main/java/server/v3Netty javac IntrusionDetectionServer.java java server.v3Netty.IntrusionDetectionServer

### 3. 运行客户端
bash
cd src/main/java/client/v3 javac IntrusionDetectionClient.java java client.v3.IntrusionDetectionClient

## API接口说明

### IntrusionDetectionService接口

#### detectIntrusion(VideoData videoData)
处理单个视频帧进行入侵检测
- 参数: VideoData - 视频帧数据
- 返回: DetectionResult - 检测结果

#### setIntrusionArea(float[][] areaPoints, int areaId)
设置入侵检测区域
- 参数:
    - areaPoints: 区域顶点坐标数组 [[x1,y1], [x2,y2], ...]
    - areaId: 区域ID
- 返回: boolean - 是否设置成功

#### clearIntrusionArea(int areaId)
清除入侵检测区域
- 参数: areaId - 区域ID
- 返回: boolean - 是否清除成功

#### getModelStatus()
获取当前模型状态
- 返回: String - 模型状态信息

#### resetTracker()
重置跟踪器
- 返回: boolean - 是否重置成功

## 配置说明

### 入侵检测区域配置
java // 设置矩形入侵区域 float[][] areaPoints = { {100, 100}, // 左上角 {500, 100}, // 右上角 {500, 400}, // 右下角 {100, 400} // 左下角 }; detectionService.setIntrusionArea(areaPoints, 1);

### 模型参数配置
java // 在OnnxModelManager中配置 modelManager.setConfidenceThreshold(0.5f); // 置信度阈值 modelManager.setNmsThreshold(0.4f); // NMS阈值

## 性能优化

1. **批量处理**: 支持批量视频帧处理
2. **GPU加速**: 可配置使用GPU进行模型推理
3. **连接池**: Netty连接池管理
4. **异步处理**: 非阻塞的请求处理

## 依赖说明

- **Netty 4.1.51.Final**: 高性能网络通信框架
- **ONNX Runtime 1.15.1**: 机器学习模型推理引擎
- **Lombok 1.18.38**: 简化Java代码编写
- **SLF4J + Logback**: 日志框架

## 注意事项

1. 确保模型文件路径正确
2. 视频格式需支持常见的图像编解码
3. 建议使用GPU加速以提高推理速度
4. 可根据实际需求调整检测阈值和区域配置
