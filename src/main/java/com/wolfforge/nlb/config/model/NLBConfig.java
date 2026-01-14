package com.wolfforge.nlb.config.model;

import java.util.ArrayList;
import java.util.List;

/**
 * NLBConfig represents the full, in-memory configuration of the Network Load Balancer.
 *
 * Why Builder Pattern:
 *  - The config is complex and has multiple optional sections.
 *  - A normal constructor would be long, error-prone, and unclear.
 *  - Builder allows step-by-step construction from parsed JSON sections.
 *  - Ensures immutability: Builder pattern makes NLBConfig immutable as
 *    config is shared across threads (Netty worker threads) and avoids
 *    accidental state changes.
 *
 * In short:
 *  Builder → collects config pieces safely
 *  Immutable NLBConfig → guarantees the running NLB never sees a partially-built config.
 *  Builder Pattern -> make fields private final and initialize in private constructor through Builder,
 *                     use inner Builder class, create instance through builder class build() method.
 */

public class NLBConfig {
    private final Listener listener;
    private final LoadBalancing loadBalancing;
    private final List<Backend> backends;
    private final HealthCheck healthCheck;
    private final ConnectionLimit connectionLimits;
    private final Logging logging;

    private NLBConfig(Builder builder){
        this.listener=builder.listener;
        this.loadBalancing=builder.loadBalancing;
        this.backends=builder.backends;
        this.healthCheck=builder.healthCheck;
        this.connectionLimits=builder.connectionLimits;
        this.logging=builder.logging;
    }

    public Listener getListener() {
        return listener;
    }

    public LoadBalancing getLoadBalancing() {
        return loadBalancing;
    }

    public List<Backend> getBackends() {
        return backends;
    }

    public HealthCheck getHealthCheck() {
        return healthCheck;
    }

    public ConnectionLimit getConnectionLimits() {
        return connectionLimits;
    }

    public Logging getLogging() {
        return logging;
    }

    //--------- Builder ---------
    public static class Builder{
        private Listener listener;
        private LoadBalancing loadBalancing;
        private List<Backend> backends = new ArrayList<>();
        private HealthCheck healthCheck;
        private ConnectionLimit connectionLimits;
        private Logging logging;

        //Builder methods
        public Builder listener(Listener l) {
            this.listener = l;
            return this;
        }

        public Builder loadBalancing(LoadBalancing lb) {
            this.loadBalancing = lb;
            return this;
        }

        public Builder backends(List<Backend> b) {
            this.backends = b;
            return this;
        }

        public Builder healthCheck(HealthCheck h) {
            this.healthCheck = h;
            return this;
        }

        public Builder connectionLimits(ConnectionLimit cl) {
            this.connectionLimits = cl;
            return this;
        }

        public Builder logging(Logging log) {
            this.logging = log;
            return this;
        }

        public NLBConfig build(){
            return new NLBConfig(this);
        }
    }
}

