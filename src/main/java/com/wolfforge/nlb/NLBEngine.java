package com.wolfforge.nlb;

import com.wolfforge.nlb.config.exception.ConfigLoaderNotFoundException;
import com.wolfforge.nlb.config.loader.ConfigLoader;
import com.wolfforge.nlb.config.loader.ConfigLoaderFactory;
import com.wolfforge.nlb.config.model.NLBConfig;
import com.wolfforge.nlb.core.backend.BackendPoolManager;
import com.wolfforge.nlb.core.backend.BackendSelector;
import com.wolfforge.nlb.core.event.BackendEventDispatcher;
import com.wolfforge.nlb.core.health.HealthChecker;
import com.wolfforge.nlb.core.strategy.LoadBalancingFactory;
import com.wolfforge.nlb.core.strategy.LoadBalancingStrategy;
import com.wolfforge.nlb.netty.NLBServerBootstrap;

/*
* NLBEngine — Singleton + Facade + Orchestrator
* It hides complexity orchestrates all subsystems
* It sits at the top as a Facade and coordinating: config loader, builder, validator, netty bootstrap, backend pool, LB strategy
*/
public class NLBEngine {
    private static NLBEngine instance = new NLBEngine();



    private NLBEngine(){ }

    public static NLBEngine getInstance(){
        return instance;
    }

    public void Start(){
        System.out.println("***** Starting Load Balancer *****");

        //Load configurations
        String configType = "json";
        String configPath = "config/config.json";
        ConfigLoader loader = ConfigLoaderFactory.getLoader(configType);
        if(loader==null){throw new ConfigLoaderNotFoundException("No ConfigLoader found for type- "+configType);}
        NLBConfig config = loader.load(configPath);

        //Initialize BackendPoolManager
        BackendPoolManager.getInstance().initialize(config.getBackends());

        //Initialize LB strategy
        LoadBalancingStrategy lbStrategy = LoadBalancingFactory.getStrategy(config.getLoadBalancing().getStrategy());

        //Initialize BackendSelector
        BackendSelector backendSelector = new BackendSelector(BackendPoolManager.getInstance(), lbStrategy, config.getConnectionLimits());

        //Initialize BackendEventDispatcher and register BackendPoolManager with it as listener.
        BackendEventDispatcher dispatcher = BackendEventDispatcher.getInstance();
        dispatcher.register(BackendPoolManager.getInstance());

        //Start health checks
        HealthChecker healthChecker = HealthChecker.getInstance();
        healthChecker.start(config.getHealthCheck(), BackendPoolManager.getInstance().getAllBackends(), dispatcher);

        //Bootstrap Netty
        NLBServerBootstrap.getInstance().bootstrapAndStart(config.getListener(), backendSelector);

    }

    public void Stop(){
        NLBServerBootstrap.getInstance().shutdownServerListener();
        BackendEventDispatcher.getInstance().shutdoun();
        HealthChecker.getInstance().shutdown();
        NLBServerBootstrap.getInstance().shutdownEventLoops();
    }
}
