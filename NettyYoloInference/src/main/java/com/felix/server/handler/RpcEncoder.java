package com.felix.server.handler;

import com.felix.common.protocol.*;
import com.felix.common.serialization.*;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;

import java.nio.charset.StandardCharsets;

public class RpcEncoder extends MessageToByteEncoder<RpcMessage> {

    private final Serializer serializer = SerializerFactory.getSerializer();

    @Override
    protected void encode(ChannelHandlerContext ctx, RpcMessage msg, ByteBuf out) throws Exception {
        // 序列化 data
        byte[] body = serializer.serialize(msg.getData());

        // dataType 也要写入
        byte[] typeBytes = msg.getDataType().getBytes(StandardCharsets.UTF_8);
        out.writeShort(msg.getMagic());                 // 魔数
        out.writeByte(msg.getVersion());               // 版本
        out.writeByte(msg.getMessageType());           // 类型
        out.writeLong(msg.getRequestId());             // 请求ID
        out.writeInt(typeBytes.length);                // dataType长度
        out.writeBytes(typeBytes);                     // dataType
        out.writeInt(body.length);                     // data长度
        out.writeBytes(body);                          // data
    }
}
