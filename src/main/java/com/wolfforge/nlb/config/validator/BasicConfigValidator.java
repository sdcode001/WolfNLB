package com.wolfforge.nlb.config.validator;

import com.wolfforge.nlb.config.exception.InvalidConfigException;
import com.wolfforge.nlb.config.model.Backend;
import com.wolfforge.nlb.config.model.NLBConfig;

import java.util.*;

/*
* Validator Pattern:
*   A straightforward Java validation pattern for multiple sub-validator methods and an error
*   list involves creating a dedicated Validator class.
* */
public class BasicConfigValidator {
    private static List<String> errors = new ArrayList<>();

    public static void validator(NLBConfig config){
        validateListener(config, errors);
        validateBackends(config, errors);
        validateStrategy(config, errors);
        validateHealthCheck(config, errors);
        validateConnectionLimits(config, errors);
        validateLogging(config, errors);
        if(!errors.isEmpty()){
            throw new InvalidConfigException(errors);
        }
    }

    private static void validateListener(NLBConfig config, List<String> errors){
       var listener = config.getListener();

       if(listener.getPort()<1 || listener.getPort()>65535){
           errors.add("Listener port must between 1 nad 65535");
       }
       if(listener.getHost().isEmpty()){
           errors.add("Listener host can't be empty");
       }
    }

    private static void validateBackends(NLBConfig config, List<String> errors){
       var backends = config.getBackends();
        //Check empty list
        if (backends == null || backends.isEmpty()) {
            errors.add("Backends list must NOT be empty");
        }

        //Tracking duplicates
        Set<String> ids = new HashSet<>();
        Set<String> hostPortPairs = new HashSet<>();

        for (int i = 0; i < backends.size(); i++) {
            Backend b = backends.get(i);
            String prefix = "backend[" + i + "] ";

            //Validate ID
            if (b.getId() == null || b.getId().isBlank()) {
                errors.add(prefix + "id must be non-empty");
            } else {
                if (!ids.add(b.getId())) {
                    errors.add(prefix + "duplicate backend id: " + b.getId());
                }
            }

            //Validate host
            if (b.getHost() == null || b.getHost().isBlank()) {
                errors.add(prefix + "host must be non-empty");
            }

            //Validate port
            int port = b.getPort();
            if (port < 1 || port > 65535) {
                errors.add(prefix + "port must be between 1 and 65535.");
            }

            //Check host + port duplicate
            if (b.getHost() != null) {
                String pair = b.getHost() + ":" + b.getPort();
                if (!hostPortPairs.add(pair)) {
                    errors.add(prefix + "duplicate host:port pair " + pair);
                }
            }

            //if strategy != weighted, you can skip this check.
            if (b.getWeight() < 1) {
                errors.add(prefix + "weight must be >= 1.");
            }
        }
    }

    //Accepted LB strategies - round-robin | least-conn | hash | weighted
    private static void validateStrategy(NLBConfig config, List<String> errors){
        var acceptedStrategies = new ArrayList<String>(Arrays.asList("round-robin", "least-conn", "hash", "weighted"));
        var strategy = config.getLoadBalancing().getStrategy();
        if(strategy == null || strategy.isBlank()){
            errors.add("Load balancing strategy must be non-empty");
        }

        if(!acceptedStrategies.contains(strategy)){
            errors.add("Load balancing strategy must be any of "+acceptedStrategies.toString());
        }

        var steakyTimeout = config.getLoadBalancing().getStickyTimeoutMs();
        if(steakyTimeout < 0){
            errors.add("Load balancing steaky-timeout must be >= 0");
        }
    }

    private static void validateHealthCheck(NLBConfig config, List<String> errors){
        var hc = config.getHealthCheck();
        //Skip all checks if disabled
        if (!hc.isEnabled()){
            return;
        }
        //intervalMs must be > 0
        if (hc.getIntervalMs() <= 0) {
            errors.add("healthCheck.intervalMs must be greater than 0");
        }
        //timeoutMs must be > 0
        if (hc.getTimeoutMs() <= 0) {
            errors.add("healthCheck.timeoutMs must be greater than 0");
        }
        //timeoutMs must be < intervalMs
        if (hc.getTimeoutMs() >= hc.getIntervalMs()) {
            errors.add("healthCheck.timeoutMs must be less than intervalMs");
        }
    }

    private static void validateConnectionLimits(NLBConfig config, List<String> errors){
        var limits = config.getConnectionLimits();
        if (limits == null) {
            errors.add("connectionLimits section is missing");
            return;
        }
        if (limits.getMaxConnections() <= 0) {
            errors.add("connectionLimits.maxConnections must be > 0");
        }
        if (limits.getPerBackendLimit() <= 0) {
            errors.add("connectionLimits.perBackendLimit must be > 0");
        }
        if (limits.getPerBackendLimit() > limits.getMaxConnections()) {
            errors.add("connectionLimits.perBackendLimit must be <= maxConnections");
        }
        if(limits.getMaxFallbackRetry() < 0){
            errors.add("connectionLimits.maxFallbackRetry must be >= 0");
        }
    }

    private static void validateLogging(NLBConfig config, List<String> errors){

    }
}
