package com.felix.server.dispatcher;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ServiceRegistry {

    private static final Map<String, Object> serviceMap = new ConcurrentHashMap<>();

    public static void register(String serviceName, Object serviceInstance) {
        serviceMap.put(serviceName, serviceInstance);
    }

    public static Object getService(String serviceName) {
        return serviceMap.get(serviceName);
    }
}