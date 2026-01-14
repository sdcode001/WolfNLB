package com.wolfforge.nlb.core.event;

import com.wolfforge.nlb.core.backend.enums.HealthState;

public final class BackendEvent {
    private final String backendId;
    private final HealthState state;

    public BackendEvent(String backendId, HealthState state) {
        this.backendId = backendId;
        this.state = state;
    }

    public String getBackendId() {
        return backendId;
    }

    public HealthState getState() {
        return state;
    }
}
