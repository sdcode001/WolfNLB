package com.wolfforge.nlb.core.backend.model;

import com.wolfforge.nlb.config.model.Backend;
import com.wolfforge.nlb.core.backend.enums.HealthState;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;


/*
* Design notes: separate config from runtime state (Flyweight + immutable config).
* Use atomics for lock-free counters to allow multiple Netty worker threads / health checker
* threads to read consistent state without contention.
* */
public class BackendNodeRuntime {
    //Immutable
    private final Backend config;
    //Mutable
    private final AtomicInteger activeConnections = new AtomicInteger(0);
    private final AtomicLong lastFailureTs = new AtomicLong(0);
    //volatile because multiple threads read/write state
    //Initial state is UNKNOWN and will be marked UP/DOWN by health-check
    private volatile HealthState healthState = HealthState.UNKNOWN;

    public BackendNodeRuntime(Backend config){
        this.config = config;
    }

    public int incrementConnections(){
        return this.activeConnections.incrementAndGet();
    }

    public int decrementConnections(){
        int value = this.activeConnections.decrementAndGet();
        return Math.max(0, value);
    }

    public int getActiveConnections() {
        return this.activeConnections.get();
    }

    public void markUp() {
        this.healthState = HealthState.UP;
    }

    public void markDown() {
        this.healthState = HealthState.DOWN;
        this.lastFailureTs.set(System.currentTimeMillis());
    }

    public boolean isHealthy() {
        return healthState == HealthState.UP;
    }

    public HealthState getHealthState() {
        return healthState;
    }

    public Backend getConfig() {
        return config;
    }

    public long getLastFailureTs() {
        return lastFailureTs.get();
    }
}
