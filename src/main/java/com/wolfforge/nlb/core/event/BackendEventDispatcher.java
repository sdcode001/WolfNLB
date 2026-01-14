package com.wolfforge.nlb.core.event;

import com.wolfforge.nlb.core.health.HealthEventListener;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


/**
 * BackendEventDispatcher is responsible for asynchronously delivering backend
 * health state change events (UP/DOWN) to all registered listeners.
 *
 * This class decouples health-check logic from backend pool management by
 * implementing the Observer and Singleton pattern.
 *
 * Events are dispatched using a bounded executor to ensure:
 *  - Health check tasks are never blocked by slow listeners
 *  - Backend pool updates happen asynchronously
 *  - Event storms do not overwhelm the system
 */
public class BackendEventDispatcher {
    private static BackendEventDispatcher instance = new BackendEventDispatcher();
    private final List<HealthEventListener> listeners = new CopyOnWriteArrayList<>();
    //bounded executor with 4 threads
    private final ExecutorService executor = Executors.newFixedThreadPool(4);

    private BackendEventDispatcher(){}

    public static BackendEventDispatcher getInstance(){
        return instance;
    }

    public void register(HealthEventListener listener){
        this.listeners.add(listener);
    }

    public void unregister(HealthEventListener listener){
        this.listeners.remove(listener);
    }

    //dispatch event to all the listeners asynchronously.
    public void dispatch(BackendEvent event){
        for (HealthEventListener listner : listeners) {
            executor.submit(() -> {
                listner.onBackendEvent(event);
            });
        };
    }

    public void shutdoun(){
        if(this.executor!=null) {
            this.executor.shutdown();
        }
    }
}
