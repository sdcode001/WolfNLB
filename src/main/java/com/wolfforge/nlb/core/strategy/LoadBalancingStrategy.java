package com.wolfforge.nlb.core.strategy;

import com.wolfforge.nlb.core.backend.model.BackendNodeRuntime;
import com.wolfforge.nlb.core.strategy.model.ClientContext;
import java.util.List;

public interface LoadBalancingStrategy {
    BackendNodeRuntime pickBackend(List<BackendNodeRuntime> activeBackends, ClientContext ctx);
}
