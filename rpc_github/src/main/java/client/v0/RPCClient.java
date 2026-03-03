package client.v0;

import domain.RPCRequest0;
import domain.RPCResponse0;

public interface RPCClient {
    RPCResponse0 sendRequest(RPCRequest0 request);
}
