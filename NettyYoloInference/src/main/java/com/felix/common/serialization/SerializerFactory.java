package com.felix.common.serialization;

public class SerializerFactory {

    private static final Serializer serializer = new JsonSerializer();

    public static Serializer getSerializer() {
        return serializer;
    }
}
