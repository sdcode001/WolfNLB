package com.wolfforge.nlb.core.strategy;

import com.wolfforge.nlb.core.backend.model.BackendNodeRuntime;
import com.wolfforge.nlb.core.strategy.model.ClientContext;
import java.util.List;

/*
* Use Cases:
*   Perfect for long-lived connections
*   Good when client workloads vary heavily
*   Prevents overloading a slow backend
* */
public class LeastConnectionStrategy implements LoadBalancingStrategy{

    public LeastConnectionStrategy(){

    }

    @Override
    public BackendNodeRuntime pickBackend(List<BackendNodeRuntime> activeBackends, ClientContext ctx) {
        int minConn = Integer.MAX_VALUE;
        BackendNodeRuntime target = null;
        for(var backend: activeBackends){
            if(backend.getActiveConnections() < minConn){
                minConn = backend.getActiveConnections();
                target = backend;
            }
        }
        return target;
    }
}
