package com.wolfforge.nlb.core.health;

import com.wolfforge.nlb.core.backend.enums.HealthState;
import com.wolfforge.nlb.core.backend.model.BackendNodeRuntime;
import com.wolfforge.nlb.core.event.BackendEvent;
import com.wolfforge.nlb.core.event.BackendEventDispatcher;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * HealthCheckTask performs an individual health probe for a single backend node.
 *
 * It implements classical Circuit Breaker behavior using consecutive
 * success and failure thresholds to avoid backend flapping.
 *
 * Responsibilities:
 *  - Perform a TCP-based liveness probe with a configured timeout
 *  - Track consecutive probe successes and failures
 *  - Detect backend state transitions (UP <-> DOWN)
 *  - Emit BackendEvent notifications ONLY when a state change occurs
 *
 * This task never modifies backend pools directly; it only publishes events
 * via BackendEventDispatcher.
 */
public class HealthCheckTask implements Runnable{
    private final BackendNodeRuntime backend;
    private final BackendEventDispatcher dispatcher;
    private final long timeoutMs;
    private final int failureThreshold;
    private final int successThreshold;

    private final AtomicInteger consecutiveFailures = new AtomicInteger(0);
    private final AtomicInteger consecutiveSuccesses = new AtomicInteger(0);
    private volatile HealthState lastKnownStatus = HealthState.UNKNOWN;

    public HealthCheckTask(BackendNodeRuntime backend, BackendEventDispatcher dispatcher, long timeoutMs, int failureThreshold, int successThreshold) {
        this.backend = backend;
        this.dispatcher = dispatcher;
        this.timeoutMs = timeoutMs;
        this.failureThreshold = failureThreshold;
        this.successThreshold = successThreshold;
    }

    @Override
    public void run() {
        boolean tcpConnectSuccess = this.tcpProbe(this.backend, this.timeoutMs);

        if(tcpConnectSuccess){
            consecutiveFailures.set(0);
            int successCount = consecutiveSuccesses.incrementAndGet();

            if(successCount >= successThreshold && !lastKnownStatus.equals(HealthState.UP)){
                lastKnownStatus = HealthState.UP;
                dispatcher.dispatch(new BackendEvent(backend.getConfig().getId(), HealthState.UP));
            }
        }
        else{
            consecutiveSuccesses.set(0);
            int failureCount = consecutiveFailures.incrementAndGet();

            if(failureCount >= failureThreshold && !lastKnownStatus.equals(HealthState.DOWN)){
                lastKnownStatus = HealthState.DOWN;
                dispatcher.dispatch(new BackendEvent(backend.getConfig().getId(), HealthState.DOWN));
            }
        }
    }

    /**
     * It's default TCP health check.
     * It's effectively a Layer-4 (TCP) liveness check.
     * It checks- Is the backend able to complete a TCP handshake within timeout.
    * */
    private boolean tcpProbe(BackendNodeRuntime backend, long timeoutMs){
        try(Socket socket = new Socket()){
            socket.connect(new InetSocketAddress(backend.getConfig().getHost(), backend.getConfig().getPort()),
                    (int)timeoutMs
            );
           return true;
        }
        catch(Exception ex){
            System.out.println(ex.getMessage()+" with "+backend.getConfig().getHost()+":"+backend.getConfig().getPort());
            return false;
        }
    }
}
