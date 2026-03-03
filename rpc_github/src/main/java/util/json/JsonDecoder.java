package util.json;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import domain.RPCRequest;
import domain.RPCResponse;

import java.nio.charset.StandardCharsets;
import java.util.List;

// ByteToMessageDecoder 是 入站解码器，作用是把 字节流 (ByteBuf) 转成 Java 对象。
public class JsonDecoder extends ByteToMessageDecoder {
    // ObjectMapper 是 Jackson 的 JSON 解析器。线程安全，可以复用，所以使用 static final。避免每条消息都创建新对象，提高性能。
    private static final ObjectMapper objectMapper = new ObjectMapper();
    // 防止客户端发送 超大消息导致服务端 OOM。
    private static final int MAX_FRAME_LENGTH = 10 * 1024 * 1024; // 10MB

    // decode 方法会被 Netty 自动调用，每当有新的字节到达时，就会触发。
    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        // 如果当前缓冲区字节数超过 10MB：丢弃数据 (skipBytes)；抛出异常，防止继续处理。
        if (in.readableBytes() > MAX_FRAME_LENGTH) {
            in.skipBytes(in.readableBytes());
            throw new IllegalArgumentException("数据包长度超过最大值：" + MAX_FRAME_LENGTH);
        }

        /**
         * 【读取字节数组】
         * in.readableBytes() 返回当前 ByteBuf 可读的字节数。
         * 创建字节数组并读取所有数据。
         * 前提：这个解码器假设 上层已经保证每次读到的 ByteBuf 都是完整的消息，即已经使用了 LengthFieldBasedFrameDecoder 或者其他长度分帧方式。
         * 注意：如果没有长度分帧，可能会遇到 半包/粘包问题，导致 JSON 解析失败。
         */
        byte[] bytes = new byte[in.readableBytes()];
        in.readBytes(bytes);

        try {
            /**
             * 【解析 JSON】
             * bytes 转成字符串，方便 Jackson 解析。
             * readTree 会把 JSON 转成 树形结构 JsonNode，方便检查字段。
             * 这里 不会直接解析成对象，先做判断。
             */
            String jsonStr = new String(bytes, StandardCharsets.UTF_8);
            JsonNode root = objectMapper.readTree(jsonStr);

            /**
             * 【判断消息类型】
             * 思路：
             * -RPCRequest 的 JSON 一定包含字段 "methodName"。
             * -如果有 "methodName" → 解析成 RPCRequest。
             * -否则 → 解析成 RPCResponse。
             * 使用 treeToValue 将 JsonNode 转成具体对象。
             * 优点：不依赖异常来判断类型，避免性能损耗 ; 安全、可控。
             */
            if (root.has("methodName")) {
                out.add(objectMapper.treeToValue(root, RPCRequest.class));
            } else {
                out.add(objectMapper.treeToValue(root, RPCResponse.class));
            }

            /**
             * 【异常处理】
             * 如果 JSON 解析失败，会抛出异常。
             * 捕获异常，并抛出一个 RuntimeException，让 Netty 框架处理。
             * 优点：异常信息会包含原始 JSON 字符串，方便调试。
             */
        } catch (Exception e) {
            ctx.fireExceptionCaught(new RuntimeException("JSON 解析失败: " + new String(bytes, StandardCharsets.UTF_8), e));
        }
    }
}
