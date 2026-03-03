package com.felix.server.dispatcher;

import com.felix.common.model.RpcRequest;

import java.lang.reflect.Method;
import java.util.Arrays;

public class RpcDispatcher {

    public static Object dispatch(RpcRequest request) throws Exception {
        Object service = ServiceRegistry.getService(request.getServiceName());
        if (service == null) {
            throw new RuntimeException("Service not found: " + request.getServiceName());
        }

        Method method = service.getClass().getMethod(
                request.getMethodName(),
                request.getParamTypes()
        );

        return method.invoke(service, request.getParameters());
    }
}
