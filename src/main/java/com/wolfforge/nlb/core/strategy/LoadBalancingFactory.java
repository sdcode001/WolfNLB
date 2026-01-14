package com.wolfforge.nlb.core.strategy;

public class LoadBalancingFactory {

    public static LoadBalancingStrategy getStrategy(String strategyName){
        LoadBalancingStrategy strategy = null;
        if(strategyName.equals("round-robin")){
           strategy = new RoundRobinStrategy();
        } else if (strategyName.equals("least-conn")) {
           strategy = new LeastConnectionStrategy();
        } else if (strategyName.equals("hash")) {
           strategy = new HashBasedStrategy();
        } else if (strategyName.equals("weighted")) {
           strategy = new WeightedStrategy();
        }
        return strategy;
    }

}
