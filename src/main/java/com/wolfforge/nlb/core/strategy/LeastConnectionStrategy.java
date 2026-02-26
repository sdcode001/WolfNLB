package com.wolfforge.nlb.core.strategy;

import com.wolfforge.nlb.core.backend.model.BackendNodeRuntime;
import com.wolfforge.nlb.core.strategy.model.ClientContext;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

/*
* Use Cases:
*   Perfect for long-lived connections
*   Good when client workloads vary heavily
*   Prevents overloading a slow backend
* */
public class LeastConnectionStrategy implements LoadBalancingStrategy{
    private final AtomicInteger tieBreakerIndex = new AtomicInteger(0);

    public LeastConnectionStrategy(){

    }

    /*
    * Select backend with the minimum active connections.
    * If multiple backends share the same minimum, distribute traffic evenly using round-robin.
    * */
    @Override
    public BackendNodeRuntime pickBackend(List<BackendNodeRuntime> activeBackends, ClientContext ctx) {
        int minConn = Integer.MAX_VALUE;
        List<BackendNodeRuntime> candidates = new ArrayList<>();

        for (BackendNodeRuntime backend : activeBackends) {
            int conn = backend.getActiveConnections();

            if (conn < minConn) {
                minConn = conn;
                candidates.clear();
                candidates.add(backend);
            } else if (conn == minConn) {
                candidates.add(backend);
            }
        }

        if (candidates.isEmpty()) {
            return null;
        }

        // Round-robin among
        int current = tieBreakerIndex.getAndIncrement();
        int position = (int)Math.abs(current % candidates.size());
        if(current > Long.MAX_VALUE - 1_000_000_000L){
            tieBreakerIndex.compareAndSet(current + 1, 0);
        }
        return candidates.get(position);
    }
}
