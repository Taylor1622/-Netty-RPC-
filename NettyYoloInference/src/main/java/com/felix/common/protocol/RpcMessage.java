package com.felix.common.protocol;

import lombok.Getter;
import lombok.Setter;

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
