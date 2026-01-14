package com.wolfforge.nlb.config.model;

public class HealthCheck {
    private boolean enabled;
    private long intervalMs;
    private long timeoutMs;

    public boolean isEnabled() {
        return enabled;
    }

    public long getIntervalMs() {
        return intervalMs;
    }

    public long getTimeoutMs() {
        return timeoutMs;
    }
}

