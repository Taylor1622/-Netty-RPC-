package com.felix.common.serialization;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.DeserializationFeature;

import java.nio.charset.StandardCharsets;

public class JsonSerializer implements Serializer {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    static {
        // 忽略未知字段
        objectMapper.configure(
                DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES,
                false
        );
    }

    @Override
    public byte[] serialize(Object obj) {
        try {
            String json = objectMapper.writeValueAsString(obj);
            return json.getBytes(StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new RuntimeException("JSON serialize error", e);
        }
    }


    // 推荐使用这个方法（指定类型）
    public <T> T deserialize(byte[] bytes, Class<T> clazz) {
        try {
            String json = new String(bytes, StandardCharsets.UTF_8);
            return objectMapper.readValue(json, clazz);
        } catch (Exception e) {
            throw new RuntimeException("JSON deserialize error", e);
        }
    }
}
