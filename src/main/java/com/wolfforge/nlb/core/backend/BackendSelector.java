package com.wolfforge.nlb.core.backend;

import com.wolfforge.nlb.config.model.ConnectionLimit;
import com.wolfforge.nlb.core.backend.exception.NoBackendAvailableException;
import com.wolfforge.nlb.core.backend.model.BackendNodeRuntime;
import com.wolfforge.nlb.core.strategy.LoadBalancingStrategy;
import com.wolfforge.nlb.core.strategy.model.ClientContext;
import java.util.List;

/*
* Design Pattern- Fascade
*
*  BackendSelector combines BackendPoolManager and LoadBalancingStrategy to
*  select a valid backend for each request and hides the complexities and
*  dependencies of the underlying subsystems.
*
*  It also handles fallback and retry logic to select backend.
* */
public class BackendSelector {
    private BackendPoolManager poolManager;
    private LoadBalancingStrategy strategy;
    private ConnectionLimit connectionLimit;

    public BackendSelector(BackendPoolManager poolManager, LoadBalancingStrategy strategy, ConnectionLimit connectionLimit) {
        this.poolManager = poolManager;
        this.strategy = strategy;
        this.connectionLimit = connectionLimit;
    }

    public BackendNodeRuntime selectBackend(ClientContext ctx) throws RuntimeException{
        List<BackendNodeRuntime> activeList = poolManager.getActiveBackends();
        if (activeList.isEmpty()) {
            throw new NoBackendAvailableException("403: No active backend found");
        }

        BackendNodeRuntime candidate = null;

        //First attempt uses the LB strategy normally
        candidate = strategy.pickBackend(activeList, ctx);

        if(isValidBackend(candidate)){
            return candidate;
        }

        //Fallback logic and Retry mechanism(Try next backend)
        int size = activeList.size();
        // Find the index of the strategy-picked backend (if present)
        int strategyIndex = activeList.indexOf(candidate);
        if (strategyIndex < 0) {
            strategyIndex = 0;
        }

        //Try next backends circularly
        for (int retry = 1; retry <= connectionLimit.getMaxFallbackRetry(); retry++) {
            int nextIndex = (strategyIndex + retry) % size;
            BackendNodeRuntime fallbackNode = activeList.get(nextIndex);
            if (isValidBackend(fallbackNode)) {
                return fallbackNode;
            }
        }

        throw new NoBackendAvailableException("403: No suitable backend found after fallback attempts");
    }

    private boolean isValidBackend(BackendNodeRuntime backend){
        if(backend==null){return false;}
        if(!backend.isHealthy()){return false;}
        if(backend.getActiveConnections() >= connectionLimit.getPerBackendLimit()){return false;}
        return true;
    }
}
