package util.json;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;

// MessageToByteEncoder<T> 是 Netty 的出站编码器基类。
// 它会在消息写入管道时被调用，把 Java 对象 T 编码成 ByteBuf。
// 这里泛型是 Object，意味着可以编码任意对象（RPCRequest、RPCResponse 等）。
public class JsonEncoder extends MessageToByteEncoder<Object> {

    /**
     * 【全局 ObjectMapper】
     * -Jackson 的 ObjectMapper 用于将 Java 对象转换成 JSON 字节。
     * -static final 保证线程安全和复用，避免每条消息都创建对象。
     */
    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected void encode(ChannelHandlerContext ctx, Object msg, ByteBuf out) throws Exception {
        // objectMapper.writeValueAsBytes(msg)把 msg 对象序列化为 JSON 格式的字节数组。Jackson 会根据对象的字段生成 JSON，默认包含所有可访问属性。
        byte[] bytes = objectMapper.writeValueAsBytes(msg);
        // out.writeBytes(bytes)将 JSON 字节写入 Netty 的 ByteBuf。这是最终要发送到网络上的字节流。
        out.writeBytes(bytes);
    }
}
