package com.wolfforge.nlb.config.model;


/*
 * Listener:
 * - Defines where the NLB accepts incoming client connections.
 * - "host" + "port" together decide the network interface and port to bind.
 *
 * host:
 * - 0.0.0.0 = bind to ALL interfaces (public + private). External clients can reach the NLB.
 * - 127.0.0.1 = bind only to localhost. Only local machine can connect.
 * - Specific IP (e.g., 10.0.1.5) = bind to that single NIC. Only traffic on that interface is accepted.
 *
 * Summary:
 * - 0.0.0.0 → external & internal connections allowed.
 * - localhost / specific IP → restricts who can reach the load balancer.
 */

public class Listener {
    private String host;
    private int port;

    public String getHost() {
        return host;
    }

    public int getPort() {
        return port;
    }
}
