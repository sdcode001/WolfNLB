package com.wolfforge.nlb.config.model;

public class Backend {
    private String id;
    private String host;
    private int port;
    private int weight;

    public String getId() {
        return id;
    }

    public String getHost() {
        return host;
    }

    public int getPort() {
        return port;
    }

    public int getWeight() {
        return weight;
    }
}

