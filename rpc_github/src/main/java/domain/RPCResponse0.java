package domain;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * v1.0
 * 上个例子中response传输的是User对象，显然在一个应用中我们不可能只传输一种类型的数据
 * 由此我们将传输对象抽象成为Object
 * Rpc需要经过网络传输，有可能失败，类似于http，引入状态码和状态信息表示服务调用成功还是失败
 */
@Data
@Builder
public class RPCResponse0 implements Serializable {
    // 状态信息
    private int code;
    private String message;
    // 具体数据
    private Object data;

    public static RPCResponse0 success(Object data) {
        return RPCResponse0.builder().code(200).data(data).build();
    }
    public static RPCResponse0 fail() {
        return RPCResponse0.builder().code(500).message("服务器发生错误").build();
    }
}
