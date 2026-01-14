package com.wolfforge.nlb.core.backend;

import com.wolfforge.nlb.config.model.Backend;
import com.wolfforge.nlb.core.backend.enums.HealthState;
import com.wolfforge.nlb.core.backend.model.BackendNodeRuntime;
import com.wolfforge.nlb.core.event.BackendEvent;
import com.wolfforge.nlb.core.health.HealthEventListener;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

/*
* Design Pattern - Singleton
* Purpose: Canonical store & thread-safe operations for all backends. Only class that
*          mutates runtime state.
*
* */
public class BackendPoolManager implements HealthEventListener {
    private static BackendPoolManager instance = new BackendPoolManager();
    // Fast O(1) backend lookup by ID; concurrent reads/writes across threads.
    private final ConcurrentHashMap<String, BackendNodeRuntime> backendsById = new ConcurrentHashMap<>();

    // Immutable snapshot of currently healthy backends; CopyOnWrite allows lock-free iteration during load-balancing.
    private final CopyOnWriteArrayList<BackendNodeRuntime> activeBackends = new CopyOnWriteArrayList<>();

    // Snapshot of all configured backends (healthy or unhealthy); used for health checks and admin operations.
    private final CopyOnWriteArrayList<BackendNodeRuntime> allBackends = new CopyOnWriteArrayList<>();

    // Track total active connections across all backends; atomic for thread-safe increments/decrements during request routing.
    private final AtomicInteger totalActiveConnections = new AtomicInteger(0);

    private BackendPoolManager(){ }

    public static BackendPoolManager getInstance(){
        return instance;
    }

    public void initialize(List<Backend> backends){
        System.out.println("***** Initializing backend-pool-manager *****");
        backendsById.clear();
        activeBackends.clear();
        allBackends.clear();

        for(Backend item: backends){
           BackendNodeRuntime node = new BackendNodeRuntime(item);
           backendsById.put(item.getId(), node);
           allBackends.add(node);
        }
        System.out.println("***** Initialization backend-pool-manager completed *****");
    }

    public List<BackendNodeRuntime> getAllBackends(){
        //Return an immutable snapshot so no external mutation is possible
        return Collections.unmodifiableList(allBackends);
    }

    public List<BackendNodeRuntime> getActiveBackends(){
        //Return an immutable snapshot so no external mutation is possible
        return Collections.unmodifiableList(activeBackends);
    }

    public BackendNodeRuntime getBackendById(String id){
        return backendsById.get(id);
    }

    private void markBackendUp(String id){
        BackendNodeRuntime node = backendsById.get(id);
        if(node==null) {return;}
        node.markUp();
        if(!activeBackends.contains(node)){
            //addIfAbsent(): optimized for COW list.
            activeBackends.addIfAbsent(node);
        }
    }

    private void markBackendDown(String id){
        BackendNodeRuntime node = backendsById.get(id);
        if(node==null) {return;}
        node.markDown();
        activeBackends.remove(node);
    }

    public void adjustWeight(String id, int newWeight){
        BackendNodeRuntime node = backendsById.get(id);

    }

    public void incrementConnection(String nodeId){
        BackendNodeRuntime node = backendsById.get(nodeId);
        if(node==null){ return; }
        node.incrementConnections();
        totalActiveConnections.incrementAndGet();

    }

    public void decrementConnection(String nodeId){
        BackendNodeRuntime node = backendsById.get(nodeId);
        if(node==null){ return; }
        node.decrementConnections();
        totalActiveConnections.decrementAndGet();

    }

    @Override
    public void onBackendEvent(BackendEvent event) {
         if(event!=null){
             if(event.getState().equals(HealthState.UP)){
                 markBackendUp(event.getBackendId());
                 System.out.println("Backend UP: " + event.getBackendId());
             }
             else if(event.getState().equals(HealthState.DOWN)){
                 markBackendDown(event.getBackendId());
                 System.out.println("Backend DOWN: " + event.getBackendId());
             }
         }
    }


}
