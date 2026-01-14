package com.wolfforge.nlb.core.strategy;

import com.wolfforge.nlb.core.backend.model.BackendNodeRuntime;
import com.wolfforge.nlb.core.strategy.model.ClientContext;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/*
* Use Cases:
*   Best for even traffic distribution
*   Works perfectly for stateless services
*   Simple & predictable
* */
public class RoundRobinStrategy implements LoadBalancingStrategy{
    //AtomicLong ensures lock-free, thread-safe increment
    private AtomicInteger index = new AtomicInteger(0);

    public RoundRobinStrategy(){

    }

    @Override
    public BackendNodeRuntime pickBackend(List<BackendNodeRuntime> activeBackends, ClientContext ctx) {
        int current = index.getAndIncrement();
        int position = (int)Math.abs(current % activeBackends.size());
        //Overflow protection
        if(current > Long.MAX_VALUE - 1_000_000_000L){
            index.compareAndSet(current + 1, 0);
        }
        return activeBackends.get(position);
    }
}
