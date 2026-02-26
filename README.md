# Java Netty TCP Load Balancer (NLB)

A **production-grade Layer 4 (TCP) Network Load Balancer** built in **Java using Netty**, designed for high concurrency, zero-copy bi-directional proxying, pluggable load-balancing strategies, and resilient backend health management.

This project focuses on **systems-level correctness and performance**, not just functionality — including backpressure handling, circuit-breaker health checks, graceful shutdown, and event-driven concurrency.

---

## 🚀 Features

* **High-performance TCP proxying** using Netty’s non-blocking I/O and EventLoop model
* **Zero-copy bi-directional forwarding** with `ByteBuf` reference counting
* **Pluggable load-balancing strategies**

  * Round Robin
  * Least Connections
  * Hash-based (client stickiness)
  * Weighted (capacity-aware routing)
* **Asynchronous health checks** with circuit-breaker semantics
* **Automatic failover & backend state management**
* **Backpressure handling** via Netty channel writability and `autoRead` control
* **Graceful and forceful shutdown modes**
* **Connection registry & lifecycle tracking**
* **Config-driven architecture (JSON)**
* **Observability-ready** (metrics & structured logging hooks)

---

## 🏗 Architecture Overview

```
Clients
   |
   v
[ Frontend Channel ]  (Worker EventLoop)
   |
   |  Select backend
   v
[ Backend Channel ]   (Backend EventLoop)
   |
   v
Backend Services
```

Each client TCP connection is mapped to **exactly one backend connection** and proxied **bi-directionally at the byte level**.

---

## 📁 Project Structure

```
src/main/java/com/yourcompany/nlb/
├── config/
│   ├── loader/              # JSON/YAML config loaders
│   ├── model/               # Immutable config models
│   ├── validator/          # Config validation strategies
│   └── builder/            # Config builder
├── core/
│   ├── engine/             # NLBEngine lifecycle
│   ├── backend/           # Backend pool & runtime state
│   │   ├── selector/      # Load-balancing strategies
│   │   └── health/        # Health check subsystem
│   ├── events/            # Backend event dispatcher
│   └── netty/             # Netty bootstrap & handlers
└── resources/
    └── config/
        └── nlb-config.json
```

---

## ⚙️ Configuration

The system is fully driven by a JSON configuration file.

### Example: `nlb-config.json`

```json
{
  "listener": {
    "host": "0.0.0.0",
    "port": 9000
  },

  "loadBalancing": {
    "strategy": "round-robin",
    "stickyTimeoutMs": 0
  },

  "backends": [
    {
      "id": "node-1",
      "host": "10.0.0.1",
      "port": 8081,
      "weight": 1
    },
    {
      "id": "node-2",
      "host": "10.0.0.2",
      "port": 8081,
      "weight": 1
    }
  ],

  "healthCheck": {
    "enabled": true,
    "intervalMs": 3000,
    "timeoutMs": 2000
  },

  "connectionLimits": {
    "maxConnections": 10000,
    "perBackendLimit": 5000,
    "maxFallbackRetry": 3
  },

  "logging": {
    "level": "INFO",
    "accessLog": true
  }
}
```

---

## 🧠 Design Highlights

### Event-Driven Concurrency

* Each TCP channel is bound to **one EventLoop thread for its entire lifetime**
* Eliminates locking in the hot path
* Enables massive concurrency with a small thread pool

### Zero-Copy Proxying

* Uses Netty’s `ByteBuf` reference counting
* Forwards buffers directly between channels
* Minimizes GC pressure and memory copying

### Backend State Isolation

* Immutable config objects
* Mutable runtime state stored separately
* Atomic counters for connection tracking

### Asynchronous Health System

* Health checks run independently of request handling
* State changes emitted as events
* Backend pool updates occur asynchronously

---

## 🔄 Request Flow

```
Client connects
   ↓
RequestRouterHandler
   ↓
Select backend
   ↓
Backend TCP connect
   ↓
Wire proxy handlers
   ↓
Enable autoRead
   ↓
Bi-directional forwarding
   ↓
Cleanup on close
```

---

## ⚡ Load Balancing Strategies

All strategies implement a common interface:

```
pickBackend(List<BackendNodeRuntime> activeBackends, ClientContext ctx)
```

### Supported Strategies

| Strategy          | Key          | Description                                      |
| ----------------- |------------- | ------------------------------------------------ |
| Round Robin       | round-robin  | Cycles through backends sequentially             |
| Least Connections | least-conn   | Routes to backend with fewest active connections |
| Hash-Based        |    hash      | Stable mapping using client IP or ID             |
| Weighted          |  weighted    | Distributes traffic by backend capacity          |

---

## 🩺 Health Check System

### Flow

```
Scheduler
   ↓
HealthCheckTask
   ↓
BackendEventDispatcher
   ↓
BackendPoolManager
   ↓
Update active backends
```

### Default TCP Probe

* Attempts TCP connection to backend
* Respects timeout
* Uses success/failure thresholds
* Prevents backend flapping

---

## 🔁 Backpressure Handling

If one side is slow:

* Netty marks channel as **not writable**
* Proxy disables `autoRead` on the peer
* Prevents unbounded memory growth

This propagates backpressure through the TCP stack naturally.

---

## 🛑 Graceful Shutdown

Shutdown sequence:

```
Stop accepting new connections
   ↓
Stop health checks
   ↓
Close active connections
   ↓
Drain I/O
   ↓
Shutdown EventLoops
```

Supports both:

* **Graceful drain** (default)
* **Force shutdown** (emergency)

---

## 🧪 Testing Strategy

### Functional

* Routing correctness
* Distribution validation
* Sticky session behavior

### Resilience

* Backend crash
* Backend flapping
* Network partition

### Performance

* High concurrency load tests (`wrk`, `k6`)
* Large payload forwarding

### Chaos

* Slow clients
* Connection floods
* Simultaneous backend failures

---

## ▶️ Running the Project

### Prerequisites

* Java 17+
* Maven
* Linux/macOS (recommended for epoll/kqueue)

### Build

```
mvn clean package
```

### Run

```
java -jar target/nlb.jar --config config/nlb-config.json
```

---

## 📊 Observability

Recommended metrics:

* Active connections
* Backend health state
* Health check latency
* Selection failures
* Bytes in/out

Logging:

* Backend UP/DOWN transitions
* Connection open/close
* Routing errors

---

## 🔐 Roadmap

* TLS passthrough
* Hot config reload
* Consistent hashing
* Rate limiting
* Prometheus metrics exporter
* Kubernetes readiness/liveness hooks

---

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Add tests for new functionality
4. Open a pull request

---

## 📜 License

MIT License

---

## ⭐ Final Note

This project is designed as both a **learning resource for distributed systems and networking** and a **foundation for building real-world, high-performance infrastructure components**.

If you find this useful, consider starring the repository or sharing it with others exploring Netty, TCP networking, and load balancer internals.
