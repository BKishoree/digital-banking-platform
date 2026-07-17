# Expert Level - Distributed Systems & Scalability

## Overview

Master distributed systems concepts, consensus algorithms, and large-scale architecture.

---

## 1. Distributed Systems Fundamentals

### 1.1 CAP Theorem

```
┌─────────────────────────────────────────────────────────────┐
│                      CAP THEOREM                            │
│                                                             │
│                    Consistency                              │
│                        ▲                                   │
│                       / \                                  │
│                      /   \                                 │
│                     /     \                                │
│                    /  CA   \                               │
│                   /         \                              │
│                  /     CP    \                             │
│                 /             \                            │
│                /───────────────\                           │
│         Availability ────────── Partition                  │
│                           Tolerance                        │
│                                                             │
│  CA: Traditional databases (PostgreSQL)                     │
│  CP: MongoDB, HBase, Redis Cluster                         │
│  AP: Cassandra, DynamoDB, CouchDB                          │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

**You can only pick 2 out of 3:**
- **Consistency**: Every read receives the most recent write
- **Availability**: Every request receives a response
- **Partition Tolerance**: System continues despite network failures

### 1.2 Consistency Models

| Model | Description | Example |
|-------|-------------|---------|
| **Strong** | Read returns latest write | Banking transactions |
| **Eventual** | Read eventually returns latest write | Social media feeds |
| **Causal** | Causally related operations ordered | Chat applications |
| **Linearizable** | Operations appear instantaneous | Distributed locks |

### 1.3 Distributed Transactions

```
Two-Phase Commit (2PC):
Phase 1: Prepare
  Coordinator → Participants: "Can you commit?"
  Participants → Coordinator: "Yes/No"

Phase 2: Commit
  Coordinator → Participants: "Commit/Rollback"
  Participants → Coordinator: "Acknowledged"

Problems: Blocking, Single point of failure
```

### 1.4 Consensus Algorithms

| Algorithm | Use Case | Fault Tolerance |
|-----------|----------|-----------------|
| **Paxos** | Google Chubby | f nodes |
| **Raft** | etcd, Consul | f nodes |
| **ZAB** | Zookeeper | f nodes |

**Raft Overview:**
```
Leader Election:
1. Node starts as follower
2. No leader → becomes candidate
3. Requests votes from peers
4. Majority votes → becomes leader

Log Replication:
1. Client sends command to leader
2. Leader appends to log
3. Leader replicates to followers
4. Commit after majority acknowledge
```

---

## 2. Scalability Patterns

### 2.1 Horizontal vs Vertical Scaling

| Aspect | Vertical (Scale Up) | Horizontal (Scale Out) |
|--------|---------------------|------------------------|
| Method | Bigger machine | More machines |
| Downtime | Required | None |
| Cost | Linear | Linear |
| Limit | Hardware limit | Theoretical infinite |
| Complexity | Low | High |

### 2.2 Load Balancing

```
┌─────────────────────────────────────────────────────────────┐
│                    LOAD BALANCER                            │
│                                                             │
│  Algorithms:                                                │
│  ├── Round Robin: Sequential distribution                   │
│  ├── Least Connections: Fewest active connections           │
│  ├── IP Hash: Same client → same server                    │
│  └── Weighted: Capacity-based distribution                  │
│                                                             │
└─────────────────────────────────────────────────────────────┘

                 ┌──────────┐
                 │  Client  │
                 └────┬─────┘
                      │
                 ┌────▼─────┐
                 │   LB     │
                 └────┬─────┘
          ┌───────────┼───────────┐
          ▼           ▼           ▼
    ┌──────────┐ ┌──────────┐ ┌──────────┐
    │ Server 1 │ │ Server 2 │ │ Server 3 │
    └──────────┘ └──────────┘ └──────────┘
```

### 2.3 Sharding

```
Horizontal Sharding:
┌─────────────────────────────────────────────────────────────┐
│                                                             │
│  User ID 1-1000    → Shard A (Users 1-1000)                │
│  User ID 1001-2000 → Shard B (Users 1001-2000)             │
│  User ID 2001-3000 → Shard C (Users 2001-3000)             │
│                                                             │
└─────────────────────────────────────────────────────────────┘

Sharding Strategies:
- Hash-based: hash(user_id) % num_shards
- Range-based: user_id ranges
- Geographic: by location
```

### 2.4 Partitioning

```
Vertical Partitioning:
Split tables by columns:
- Users (id, name, email)
- UserProfiles (user_id, bio, avatar)

Horizontal Partitioning:
Split rows across databases:
- Orders_2023 (orders from 2023)
- Orders_2024 (orders from 2024)
```

---

## 3. Reliability Patterns

### 3.1 Fault Tolerance

```
Redundancy:
┌─────────────────────────────────────┐
│  Primary    ◀──── Replication ────▶ │  Secondary
│  Database                            │  Database
└─────────────────────────────────────┘

Failover:
1. Primary fails
2. Health check detects failure
3. Promote secondary to primary
4. Update DNS/Routing
```

### 3.2 Disaster Recovery

| Strategy | RTO | RPO | Cost |
|----------|-----|-----|------|
| Backup/Restore | Hours | Hours | Low |
| Pilot Light | 10s min | Minutes | Medium |
| Warm Standby | Minutes | Seconds | High |
| Multi-Site | Seconds | Zero | Very High |

**RTO**: Recovery Time Objective (how fast to recover)
**RPO**: Recovery Point Objective (how much data loss acceptable)

### 3.3 Chaos Engineering

```
Principles:
1. Build hypothesis around steady state
2. Introduce real-world events
3. Observe differences
4. Fix problems before they cascade

Tools:
- Chaos Monkey (Netflix)
- Litmus (Kubernetes)
- Gremlin (Commercial)
```

### 3.4 SLA/SLO/SLI

```
SLI (Service Level Indicator):
- Latency: P99 < 500ms
- Availability: 99.9%
- Error Rate: < 0.1%

SLO (Service Level Objective):
- Target: 99.95% availability
- Budget: 21.9 minutes downtime/month

SLA (Service Level Agreement):
- Contractual commitment
- Penalties for missing SLO
```

---

## 4. Observability

### 4.1 Three Pillars

```
┌─────────────────────────────────────────────────────────────┐
│                    OBSERVABILITY                            │
│                                                             │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐        │
│  │    LOGS     │  │   METRICS   │  │   TRACES    │        │
│  │             │  │             │  │             │        │
│  │  What       │  │  How much   │  │  Where      │        │
│  │  happened   │  │  / how fast │  │  time went  │        │
│  │             │  │             │  │             │        │
│  │  ELK Stack  │  │ Prometheus  │  │  Zipkin     │        │
│  │             │  │  + Grafana  │  │  Jaeger     │        │
│  └─────────────┘  └─────────────┘  └─────────────┘        │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

### 4.2 Distributed Tracing

```
Trace ID: abc-123

Service A (10ms)
  └─ Service B (50ms)
       └─ Service C (30ms)
            └─ Database (20ms)

Total: 110ms
Bottleneck: Service B (50ms = 45%)
```

### 4.3 Alerting Best Practices

```
Good Alert:
- Symptom-based: "P99 latency > 1s for 5 minutes"
- Actionable: Someone can fix it
- Not noisy: Correct threshold

Bad Alert:
- Cause-based: "CPU > 80%"
- Not actionable: Can't do anything
- Noisy: Fires constantly
```

---

## 5. Large-Scale Architecture

### 5.1 Google Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                    GOOGLE SCALE                              │
│                                                             │
│  ┌─────────────────────────────────────────────────────┐   │
│  │                  Load Balancer                      │   │
│  │              (Global HTTP Load Balancer)            │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                             │
│  ┌─────────────────────────────────────────────────────┐   │
│  │               Edge Servers (CDN)                    │   │
│  │           (Cache static content globally)           │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                             │
│  ┌─────────────────────────────────────────────────────┐   │
│  │              Application Servers                    │   │
│  │         (Stateless, Horizontally Scaled)            │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                             │
│  ┌─────────────────────────────────────────────────────┐   │
│  │               Storage Systems                       │   │
│  │  ┌──────────┐  ┌──────────┐  ┌──────────┐         │   │
│  │  │ Bigtable │  │  Spanner │  │   GFS    │         │   │
│  │  └──────────┘  └──────────┘  └──────────┘         │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

### 5.2 Netflix Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                    NETFLIX SCALE                             │
│                                                             │
│  CDN (Open Connect)                                         │
│  ├── 1000+ edge servers worldwide                           │
│  └── Cache popular content                                  │
│                                                             │
│  Microservices (700+)                                       │
│  ├── Zuul (API Gateway)                                     │
│  ├── Eureka (Service Discovery)                             │
│  ├── Hystrix (Circuit Breaker)                              │
│  └── Ribbon (Client-side Load Balancing)                    │
│                                                             │
│  Data Stores                                                │
│  ├── MySQL (User data)                                      │
│  ├── Cassandra (Viewing history)                            │
│  ├── Redis (Session data)                                   │
│  └── S3 (Content storage)                                   │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

### 5.3 Uber Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                    UBER SCALE                                │
│                                                             │
│  Domain-Oriented Microservice Architecture (DOMA)           │
│  ├── Domain: Core business logic                            │
│  ├── Product: User-facing features                          │
│  └── Infrastructure: Shared services                        │
│                                                             │
│  Key Technologies:                                          │
│  ├── Schemaless (Custom database)                           │
│  ├── Ringpop (Consistent hashing)                           │
│  ├── TChannel (RPC protocol)                                │
│  └── Cadence (Workflow orchestration)                       │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

---

## Expert Projects

| Project | Skills Learned |
|---------|----------------|
| Distributed Transaction System | 2PC, Saga, Consensus |
| Global Chat Application | Replication, Consistency |
| Real-time Analytics Platform | Stream processing, Sharding |

---

## Checklist

- [ ] CAP theorem understood
- [ ] Consensus algorithms studied
- [ ] Can design for 1000+ TPS
- [ ] Implemented fault tolerance
- [ ] Set up observability stack
- [ ] Studied real-world architectures
