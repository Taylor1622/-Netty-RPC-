package com.felix.common.model;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class RpcRequest {
    private String serviceName;
    private String methodName;
    private Class<?>[] paramTypes;
    private Object[] parameters;
}
