package com.felix.common.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RpcResponse {
    private long requestId;
    private Object result;
    private boolean success;
    private String error;
}
