package domain;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
public class RPCResponse implements Serializable {

    private String requestId;
    private Object data;
    private String error;

    public static RPCResponse success(String requestId, Object data) {
        RPCResponse response = new RPCResponse();
        response.setRequestId(requestId);
        response.setData(data);
        return response;
    }

    public static RPCResponse fail(String requestId, String error) {
        RPCResponse response = new RPCResponse();
        response.setRequestId(requestId);
        response.setError(error);
        return response;
    }


}
