package com.wolfforge.nlb.core.health;

import com.wolfforge.nlb.config.model.HealthCheck;
import com.wolfforge.nlb.core.backend.model.BackendNodeRuntime;
import com.wolfforge.nlb.core.event.BackendEventDispatcher;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;


/**
 * HealthChecker manages the scheduling lifecycle of periodic health checks
 * for all configured backend nodes.
 *
 * It's implemented using Singleton pattern.
 *
 * It is responsible only for:
 *  - Scheduling HealthCheckTask executions at a fixed interval using ScheduledExecutorService
 *  - Managing the executor lifecycle
 */
public class HealthChecker {
    private static HealthChecker instance = new HealthChecker();
    private ScheduledExecutorService executor = null;

    private HealthChecker(){ }

    public static HealthChecker getInstance(){
        return instance;
    }

    public void start(
            HealthCheck config,
            List<BackendNodeRuntime> backends,
            BackendEventDispatcher dispatcher
    ){
        System.out.println("***** Started Health Check *****");
        //Initialize executor with same number of backend nodes
        this.executor = Executors.newScheduledThreadPool(backends.size());
        //Schedule HealthCheckTask's
        for (BackendNodeRuntime backend : backends) {
            this.executor.scheduleAtFixedRate(
                    new HealthCheckTask(backend, dispatcher, config.getTimeoutMs(), 2, 2),
                    0,
                    config.getIntervalMs(),
                    TimeUnit.MILLISECONDS
            );
        }
    }

    public void shutdown(){
        if(this.executor!=null) {
            this.executor.shutdown();
            System.out.println("***** Stopped Health Check *****");
        }
    }

}
