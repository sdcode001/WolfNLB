package com.wolfforge.nlb.config.model;

public class ConnectionLimit {
    private int maxConnections;
    private int perBackendLimit;
    private int maxFallbackRetry;

    public int getMaxConnections() {
        return maxConnections;
    }

    public int getPerBackendLimit() {
        return perBackendLimit;
    }

    public int getMaxFallbackRetry() {
        return maxFallbackRetry;
    }
}

