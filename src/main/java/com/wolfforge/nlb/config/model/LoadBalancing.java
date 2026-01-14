package com.wolfforge.nlb.config.model;

public class LoadBalancing {
    private String strategy;
    private long stickyTimeoutMs;

    public String getStrategy() {
        return strategy;
    }

    public long getStickyTimeoutMs() {
        return stickyTimeoutMs;
    }
}
