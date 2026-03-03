package com.felix.server.handler;

import com.felix.common.protocol.*;
import com.felix.common.serialization.*;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;

import java.nio.charset.StandardCharsets;
import java.util.List;

public class RpcDecoder extends ByteToMessageDecoder {

    private final Serializer serializer = SerializerFactory.getSerializer();

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        if (in.readableBytes() < 16) {  // 魔数(2) + version(1) + type(1) + requestId(8) + dataTypeLen(4)
            return;
        }

        in.markReaderIndex();
        short magic = in.readShort();
        byte version = in.readByte();
        byte messageType = in.readByte();
        long requestId = in.readLong();

        int typeLen = in.readInt();
        if (in.readableBytes() < typeLen + 4) { // +4 是 dataLength
            in.resetReaderIndex();
            return;
        }

        byte[] typeBytes = new byte[typeLen];
        in.readBytes(typeBytes);
        String dataType = new String(typeBytes, StandardCharsets.UTF_8);

        int dataLen = in.readInt();
        if (in.readableBytes() < dataLen) {
            in.resetReaderIndex();
            return;
        }

        byte[] dataBytes = new byte[dataLen];
        in.readBytes(dataBytes);

        Class<?> clazz = Class.forName(dataType);
        Object data = serializer.deserialize(dataBytes, clazz);

        // 组装 RpcMessage + 传递给下一个处理器
        RpcMessage message = new RpcMessage();
        message.setMagic(magic);
        message.setVersion(version);
        message.setMessageType(messageType);
        message.setRequestId(requestId);
        message.setDataType(dataType);
        message.setData(data);

        out.add(message);
    }
}
