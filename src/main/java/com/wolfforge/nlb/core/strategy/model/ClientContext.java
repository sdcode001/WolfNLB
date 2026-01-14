package com.wolfforge.nlb.core.strategy.model;

import java.util.Map;

public class ClientContext {
    private String clientIp;
    private int clientPort;
    private String connectionId;
    private long requestTimestamp;

    public ClientContext(String clientIp, int clientPort, String connectionId, long requestTimestamp) {
        this.clientIp = clientIp;
        this.clientPort = clientPort;
        this.connectionId = connectionId;
        this.requestTimestamp = requestTimestamp;
    }

    public String getClientIp() {
        return clientIp;
    }

    public int getClientPort() {
        return clientPort;
    }

    public String getConnectionId() {
        return connectionId;
    }

    public long getRequestTimestamp() {
        return requestTimestamp;
    }
}
