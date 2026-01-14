package com.wolfforge.nlb.core.strategy;

import com.wolfforge.nlb.core.backend.model.BackendNodeRuntime;
import com.wolfforge.nlb.core.strategy.model.ClientContext;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

/*
* WeightedStrategy- Smooth Weighted Round Robin (SW-RR)
* Smooth progressive distribution.
* Best for servers with different capacities.
* */
public class WeightedStrategy implements LoadBalancingStrategy{
    //Stores the changing "currentWeight"
    private final ConcurrentHashMap<BackendNodeRuntime, Integer> currentWeights = new ConcurrentHashMap<>();
    //Stores the constant "effectiveWeight" = backend.config.weight
    private final ConcurrentHashMap<BackendNodeRuntime, Integer> effectiveWeights = new ConcurrentHashMap<>();

    //Lock to ensure atomic updates of shared per-backend state(current-weight, effective-weight)
    private ReentrantLock lock = new ReentrantLock();

    public WeightedStrategy(){

    }

    @Override
    public BackendNodeRuntime pickBackend(List<BackendNodeRuntime> activeBackends, ClientContext ctx) {
        lock.lock();
        try {
            //Initialize weights if not present
            for (BackendNodeRuntime node : activeBackends) {
                effectiveWeights.putIfAbsent(node, node.getConfig().getWeight());
                currentWeights.putIfAbsent(node, 0);
            }

            //Step 1 — Increase currentWeights by effectiveWeights
            int totalWeight = 0;
            for (BackendNodeRuntime node : activeBackends) {
                int ew = effectiveWeights.get(node);
                int cw = currentWeights.get(node);
                cw += ew;
                currentWeights.put(node, cw);
                totalWeight += ew;
            }

            //Step 2 — Select backend with largest currentWeight
            BackendNodeRuntime best = null;
            int bestWeight = Integer.MIN_VALUE;
            for (BackendNodeRuntime node : activeBackends) {
                int cw = currentWeights.get(node);
                if (cw > bestWeight) {
                    bestWeight = cw;
                    best = node;
                }
            }

            if(best==null){return null;}

            //Step 3 — Reduce the chosen backend's currentWeight by totalWeight
            currentWeights.put(best, currentWeights.get(best) - totalWeight);

            return best;
        }
        finally {
            lock.unlock();
        }
    }
}
