# RPC架构（网络通信）

**rpc-common   → 协议层 + 序列化 + 基础模型**

**rpc-server   → 服务端网络 + 请求分发 + 服务注册**

**rpc-client   → 客户端网络 + Future + 同步调用封装**



# 1 rpc-common 模块

作用：

> 所有客户端和服务端共享的内容
>  包含协议、模型、序列化、常量

## 1.1 rpc-common/protocol ---- 自定义 RPC 协议结构

### 1.1.1 RpcMessage.java RPC统一消息体

```java
/**
 * RPC消息协议格式
 * | magic(2) |
 * | version(1) |
 * | messageType(1) |
 * | requestId(8) |
 * | dataLength(4) |
 * | string(8) |
 * | data(bytes) |
 */
@Getter
@Setter
public class RpcMessage {
    private short magic;      // 魔数
    private byte version;     // 版本
    private byte messageType; // 0=request 1=response
    private long requestId;   // 请求ID

    private String dataType;
    private Object data;      // 实际内容
}
```



### 1.1.2 MessageType.java 枚举消息类型 (避免魔法数字)

### 1.1.3 ProtocolConstant.java 协议常量



## 1.2 rpc-common/model ---- RPC请求/响应模型定义

### 1.2.1 RpcRequest.java 描述远程调用方法

### 1.2.2 RpcResponse.java 返回调用结果



## 1.3 rpc-common/serialization ---- 对象与字节数组转换

### 1.3.1.1 Serializer.java（接口）支持多种序列化实现（Kryo / JSON / Hessian）

### 1.3.2.1 JsonSerializer.java 实现 Serializer

### 1.3.3.1 SerializerFactory.java 统一获取序列化器

1.3.



## 2.1 rpc-server/server ---- 启动 Netty 服务

### 2.1.1 RpcServer.java

作用：

- 初始化 Netty
- 绑定端口
- 添加 Pipeline

### 2.1.2 ServerBootstrapFactory.java

作用：

> 负责创建并配置 Netty ServerBootstrap

可拆分结构更清晰



## 2.2 rpc-server/handler ---- Netty 编解码 + 业务处理

### 2.2.1 RpcDecoder.java

作用：

- 读取字节流
- 按协议解析
- 生成 RpcMessage

### 2.2.2 RpcEncoder.java

作用：

- 把 RpcMessage 转换为 ByteBuf

```java
package com.yolo.rpc.server.handler;

import com.yolo.rpc.common.protocol.RpcMessage;
import com.yolo.rpc.common.serialization.Serializer;
import com.yolo.rpc.common.serialization.SerializerFactory;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;

public class RpcEncoder extends MessageToByteEncoder<RpcMessage> {

    private final Serializer serializer =
            SerializerFactory.getSerializer();

    @Override
    protected void encode(ChannelHandlerContext ctx,
                          RpcMessage msg,
                          ByteBuf out) {

        // 1 序列化 data
        byte[] dataBytes = serializer.serialize(msg.getData());

        // 2 写入协议头
        out.writeShort(msg.getMagic());
        out.writeByte(msg.getVersion());
        out.writeByte(msg.getMessageType());
        out.writeLong(msg.getRequestId());

        // 3 写入数据长度
        out.writeInt(dataBytes.length);

        // 4 写入数据
        out.writeBytes(dataBytes);
    }
}
```



### 2.2.3 RpcServerHandler.java(核心类之一 🔥)

作用：

- 接收 RpcMessage
- 提交到业务线程池
- 调用 Dispatcher
- 封装 RpcResponse
- 写回客户端



## 2.3 rpc-server/dispatcher ----反射调用真正服务

### 2.3.1 ServiceRegistry.java

作用：

- 注册服务实现
- 保存 serviceName → 实例映射

### 2.3.2 RpcDispatcher.java(核心执行入口 🔥)

作用：

- 根据 serviceName 找实现类
- 反射执行方法
- 返回结果

### 2.3.3 ThreadPoolManager.java

作用：

- 管理业务线程池
- 避免IO线程阻塞



# 3.rpc-client 模块 ---- 客户端网络连接 + 同步调用封装

## 3.1 rpc-client/client

### 3.1.1  RpcClient.java(核心入口 🔥)

作用：

- 建立连接
- 发送请求
- 获取响应

### 3.1.2 ConnectionManager.java

作用：

- 管理多个连接
- 支持连接复用

可扩展负载均衡

## 3.2 rpc-client/handler

### 3.2.1 RpcClientHandler.java

作用：

- 接收服务端响应
- 唤醒对应 Future

### 3.2.2 RpcFuture.java

作用：

- 实现同步阻塞等待
- 内部用 CountDownLatch

### 3.2.3 RequestHolder.java

```
ConcurrentHashMap<Long, RpcFuture>
```

作用：

- requestId → Future 映射
- 用于匹配响应



# 4 类调用关系图

客户端：
RpcClient.send()
    ↓
RpcEncoder
    ↓
Netty
    ↓
RpcDecoder
    ↓
RpcServerHandler
    ↓
RpcDispatcher
    ↓
ServiceRegistry
    ↓
YoloServiceImpl.detect()
    ↓
RpcResponse
    ↓
RpcEncoder
    ↓
客户端 RpcClientHandler
    ↓
RpcFuture 唤醒



# 5 如果接入 YOLO 服务

在 server 模块下新增：

```
rpc-server
 ├── service
 │     ├── YoloService.java
 │     ├── YoloServiceImpl.java
 │
 ├── model
 │     ├── RoiBox.java
 │     ├── DetectionResult.java
```