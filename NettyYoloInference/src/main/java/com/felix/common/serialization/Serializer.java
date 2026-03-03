package com.felix.common.serialization;

public interface Serializer {

    byte[] serialize(Object obj);

    // JSON 反序列化需要知道具体类型
    <T> T deserialize(byte[] bytes, Class<T> clazz);
}
