package com.wolfforge.nlb.core.health;

import com.wolfforge.nlb.core.event.BackendEvent;

/*
* HealthEventListener follows Observer pattern.
* It also acts as mixin for BackendPoolManager and helps BackendEventDispatcher
* to dispatch BackendEvent which BackendPoolManager listen to
 */
public interface HealthEventListener {
    void onBackendEvent(BackendEvent event);
}
