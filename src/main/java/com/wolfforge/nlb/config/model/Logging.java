package com.wolfforge.nlb.config.model;

public class Logging {
    private String level;    // INFO / DEBUG / ERROR
    private boolean accessLog;

    public String getLevel() {
        return level;
    }

    public boolean isAccessLog() {
        return accessLog;
    }
}

