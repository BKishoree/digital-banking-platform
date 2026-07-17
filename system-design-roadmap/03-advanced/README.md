# Advanced Level - Microservices Architecture

## Overview

Master microservices patterns, event-driven architecture, and distributed systems.

---

## 1. Microservices Architecture

### 1.1 Monolith vs Microservices

| Aspect | Monolith | Microservices |
|--------|----------|---------------|
| Deployment | Single unit | Independent units |
| Scaling | Vertical | Horizontal |
| Technology | Single stack | Polyglot |
| Teams | Shared codebase | Service ownership |
| Complexity | Low initially | High initially |
| Debugging | Easy | Distributed tracing needed |

### 1.2 When to Use Microservices

```
Use Microservices When:
✓ Large team (10+ developers)
✓ Complex domain
✓ Need independent deployments
✓ Different scaling requirements
✓ Multiple technology needs

Stay Monolith When:
✓ Small team (< 5 developers)
✓ Simple domain
✓ Early stage startup
✓ Limited DevOps capability
```

### 1.3 Service Decomposition

```
By Business Capability:
├── Account Service
├── Payment Service
├── Notification Service
├── Fraud Detection Service
└── Audit Service

By Subdomain (DDD):
├── Core Domain → Account Service
├── Supporting Domain → Notification Service
└── Generic Domain → Audit Service
```

---

## 2. Core Microservices Patterns

### 2.1 API Gateway

```
┌─────────────────────────────────────────────────────────────┐
│                      API GATEWAY                            │
│                                                             │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐  │
│  │  Rate    │  │   Auth   │  │  Route   │  │  Cache   │  │
│  │ Limiting │  │  (JWT)   │  │          │  │          │  │
│  └──────────┘  └──────────┘  └──────────┘  └──────────┘  │
│                                                             │
└─────────────────────────────────────────┬───────────────────┘
                                          │
        ┌─────────────┬─────────────┬─────┘
        │             │             │
   Account Service  Payment  Notification Service
```

**Responsibilities:**
- Request routing
- Authentication
- Rate limiting
- Load balancing
- SSL termination

### 2.2 Service Discovery

```
┌─────────────────────────────────────────────────────────────┐
│                   SERVICE REGISTRY                          │
│                                                             │
│  ┌─────────────────────────────────────────────────────┐   │
│  │  Registered Services                                │   │
│  │  ├── account-service (10.0.0.1:8081)                │   │
│  │  ├── payment-service (10.0.0.2:8082)                │   │
│  │  └── notification-service (10.0.0.3:8083)           │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

**Tools:** Eureka, Consul, Zookeeper

### 2.3 Circuit Breaker

```
States:
CLOSED ───(failures > threshold)───▶ OPEN
  ▲                                   │
  │                          (timeout expires)
  │                                   ▼
  └───(success)──── HALF-OPEN ◀───(failure)
```

**Configuration:**
```yaml
resilience4j:
  circuitbreaker:
    instances:
      accountService:
        slidingWindowSize: 10
        failureRateThreshold: 50
        waitDurationInOpenState: 30s
```

### 2.4 Saga Pattern

```
Distributed Transaction:
1. Start Saga
2. Execute Step 1 (Debit Account)
3. Execute Step 2 (Credit Account)
4. Execute Step 3 (Send Notification)

On Failure:
4. Compensate Step 3 (Revert Notification)
3. Compensate Step 2 (Revert Credit)
2. Compensate Step 1 (Revert Debit)
1. End Saga
```

### 2.5 Event Sourcing

```
Traditional:
Account { id: 1, balance: 500 }  ← Only current state

Event Sourcing:
Event 1: AccountCreated { balance: 0 }
Event 2: MoneyDeposited { amount: 1000 }
Event 3: MoneyWithdrawn { amount: 500 }
Current: balance = 500 (calculated)
```

### 2.6 CQRS

```
┌─────────────────────────────────────────────────────────────┐
│                         CQRS                                │
│                                                             │
│   COMMAND SIDE                    QUERY SIDE                │
│   (Write)                        (Read)                    │
│                                                             │
│   ┌──────────┐     Events     ┌──────────┐                │
│   │ Command  │ ─────────────▶ │  Query   │                │
│   │ Handler  │                │ Handler  │                │
│   └────┬─────┘                └────┬─────┘                │
│        │                           │                       │
│        ▼                           ▼                       │
│   ┌──────────┐               ┌──────────┐                │
│   │  Event   │               │ Read DB  │                │
│   │  Store   │               │(Optimized│                │
│   └──────────┘               └──────────┘                │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

---

## 3. Data Patterns

### 3.1 Database per Service

```
Account Service          Payment Service
┌─────────────┐         ┌─────────────┐
│ PostgreSQL  │         │ PostgreSQL  │
│ accounts    │         │ payments    │
└─────────────┘         └─────────────┘

Pros: Independence, Technology choice
Cons: No joins, Eventual consistency
```

### 3.2 Shared Database

```
┌─────────────────────────────────────┐
│          PostgreSQL                 │
│  ┌──────────┐  ┌──────────┐       │
│  │ accounts │  │ payments │       │
│  └──────────┘  └──────────┘       │
└─────────────────────────────────────┘
         ▲               ▲
         │               │
   Account Service  Payment Service

Pros: ACID, Simple queries
Cons: Tight coupling, Scaling issues
```

### 3.3 Event-Driven Data

```
Account Service
    │
    ▼ (publishes AccountCreated event)
Kafka Topic
    │
    ├──▶ Payment Service (updates read model)
    └──▶ Notification Service (sends welcome email)
```

---

## 4. Communication Patterns

### 4.1 Synchronous (REST/gRPC)

```
┌─────────────┐    HTTP    ┌─────────────┐
│  Service A  │ ─────────▶ │  Service B  │
└─────────────┘            └─────────────┘

Use: Real-time queries, Simple operations
```

### 4.2 Asynchronous (Events)

```
┌─────────────┐            ┌─────────────┐
│  Service A  │ ─────────▶ │    Queue    │
└─────────────┘            └──────┬──────┘
                                  │
                           ┌──────▼──────┐
                           │  Service B  │
                           └─────────────┘

Use: Decoupled operations, Event-driven
```

### 4.3 Comparison

| Aspect | Synchronous | Asynchronous |
|--------|-------------|--------------|
| Coupling | Tight | Loose |
| Latency | High (waiting) | Low (immediate) |
| Reliability | Lower | Higher |
| Complexity | Lower | Higher |
| Use Case | Queries | Commands/Events |

---

## 5. Deployment Patterns

### 5.1 Docker

```dockerfile
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

### 5.2 Kubernetes

```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: account-service
spec:
  replicas: 3
  selector:
    matchLabels:
      app: account-service
  template:
    spec:
      containers:
        - name: account-service
          image: account-service:latest
          ports:
            - containerPort: 8080
```

### 5.3 CI/CD Pipeline

```
Code Push → Build → Test → Deploy to Staging → Deploy to Production
    │                                              │
    └── Automated ────────────────────────────────┘
```

---

## Advanced Projects

| Project | Skills Learned |
|---------|----------------|
| Banking Microservices | All patterns combined |
| E-commerce Platform | Event-driven, CQRS |
| Real-time Analytics | Kafka, Stream processing |

---

## Checklist

- [ ] Microservices patterns understood
- [ ] Can design service decomposition
- [ ] Implemented circuit breaker
- [ ] Used event sourcing
- [ ] Applied CQRS
- [ ] Docker containerization done
- [ ] Kubernetes basics covered
