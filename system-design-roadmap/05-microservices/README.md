# Microservices Complete Guide

## Overview

Deep dive into microservices architecture, patterns, and best practices.

---

## 1. Microservices Fundamentals

### 1.1 What Are Microservices?

```
Monolith:
┌─────────────────────────────────────┐
│           Single Application        │
│  ┌─────────┐ ┌─────────┐          │
│  │ Module A │ │ Module B │          │
│  └─────────┘ └─────────┘          │
│  ┌─────────┐ ┌─────────┐          │
│  │ Module C │ │ Module D │          │
│  └─────────┘ └─────────┘          │
└─────────────────────────────────────┘

Microservices:
┌──────────┐ ┌──────────┐ ┌──────────┐
│Service A │ │Service B │ │Service C │
└──────────┘ └──────────┘ └──────────┘
┌──────────┐ ┌──────────┐ ┌──────────┐
│Service D │ │Service E │ │Service F │
└──────────┘ └──────────┘ └──────────┘
```

### 1.2 Key Principles

| Principle | Description |
|-----------|-------------|
| **Single Responsibility** | One service, one job |
| **Autonomy** | Independent development/deployment |
| **Decentralized** | Data management per service |
| **Resilience** | Design for failure |
| **Observability** | Monitor everything |
| **Automation** | CI/CD, Infrastructure as Code |

---

## 2. Core Patterns

### 2.1 Service Communication

```
Synchronous:
┌──────────┐  HTTP/gRPC  ┌──────────┐
│Service A │ ──────────▶ │Service B │
└──────────┘             └──────────┘

Asynchronous:
┌──────────┐             ┌──────────┐
│Service A │ ──────────▶ │  Queue   │
└──────────┘             └────┬─────┘
                              │
                       ┌──────▼──────┐
                       │  Service B  │
                       └─────────────┘
```

### 2.2 API Gateway Pattern

```
┌─────────────────────────────────────────────────────────────┐
│                      API GATEWAY                            │
│                                                             │
│  Client Request                                             │
│       │                                                     │
│       ▼                                                     │
│  ┌──────────┐                                               │
│  │  Route   │ ──▶ /api/accounts ──▶ Account Service        │
│  │          │ ──▶ /api/payments ──▶ Payment Service        │
│  │          │ ──▶ /api/notify ───▶ Notification Service    │
│  └──────────┘                                               │
│                                                             │
│  Cross-cutting concerns:                                    │
│  ├── Authentication                                         │
│  ├── Rate Limiting                                          │
│  ├── Logging                                                │
│  └── Monitoring                                             │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

### 2.3 Service Discovery

```
┌─────────────────────────────────────────────────────────────┐
│                   SERVICE DISCOVERY                         │
│                                                             │
│  ┌─────────────────────────────────────────────────────┐   │
│  │              Service Registry                       │   │
│  │                                                     │   │
│  │  Service A ──▶ 10.0.0.1:8081                       │   │
│  │  Service B ──▶ 10.0.0.2:8082                       │   │
│  │  Service C ──▶ 10.0.0.3:8083                       │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                             │
│  Types:                                                     │
│  ├── Client-side: Eureka                                    │
│  └── Server-side: DNS                                       │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

### 2.4 Circuit Breaker

```
┌─────────────────────────────────────────────────────────────┐
│                    CIRCUIT BREAKER                          │
│                                                             │
│  CLOSED ─────(failures > threshold)────▶ OPEN              │
│    ▲                                        │               │
│    │                                        │               │
│  (success)                          (timeout expires)       │
│    │                                        │               │
│    │                                        ▼               │
│    └────────────(success)────── HALF-OPEN ◀──┘              │
│                          (failure)                          │
│                                                             │
│  Configuration:                                             │
│  - Failure threshold: 50%                                   │
│  - Wait duration: 30s                                       │
│  - Half-open calls: 3                                       │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

### 2.5 Saga Pattern

```
┌─────────────────────────────────────────────────────────────┐
│                    SAGA PATTERN                             │
│                                                             │
│  Orchestration:                                             │
│  ┌─────────────────────────────────────────────────────┐   │
│  │              Saga Orchestrator                       │   │
│  │                                                     │   │
│  │  1. Validate ──▶ 2. Debit ──▶ 3. Credit ──▶ 4. Done│   │
│  │                                                     │   │
│  │  Compensation: 4. Revert ── 3. Revert ── 2. Revert  │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                             │
│  Choreography:                                              │
│  ┌──────────┐    ┌──────────┐    ┌──────────┐             │
│  │Service A │───▶│Service B │───▶│Service C │             │
│  └──────────┘    └──────────┘    └──────────┘             │
│       │               │               │                    │
│       └───────────────┴───────────────┘                    │
│                   (events)                                  │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

### 2.6 Event Sourcing

```
┌─────────────────────────────────────────────────────────────┐
│                    EVENT SOURCING                           │
│                                                             │
│  Traditional:                                               │
│  Account { id: 1, balance: 500 }  ← Only current state    │
│                                                             │
│  Event Sourcing:                                            │
│  ┌─────────────────────────────────────────────────────┐   │
│  │  Event Store                                        │   │
│  │                                                     │   │
│  │  Event 1: AccountCreated { balance: 0 }            │   │
│  │  Event 2: MoneyDeposited { amount: 1000 }          │   │
│  │  Event 3: MoneyWithdrawn { amount: 500 }           │   │
│  │                                                     │   │
│  │  Current: balance = 500 (replay events)            │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                             │
│  Benefits:                                                  │
│  ├── Complete audit trail                                   │
│  ├── Time travel (replay at any point)                      │
│  ├── Debugging (reproduce issues)                           │
│  └── Analytics (multiple projections)                       │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

### 2.7 CQRS

```
┌─────────────────────────────────────────────────────────────┐
│                         CQRS                                │
│                                                             │
│  ┌───────────────────┐       ┌───────────────────┐         │
│  │    WRITE SIDE     │       │    READ SIDE      │         │
│  │                   │       │                   │         │
│  │  Commands ──▶     │       │     ◀── Queries   │         │
│  │                   │       │                   │         │
│  │  ┌─────────────┐ │ Events│ ┌─────────────┐   │         │
│  │  │ Event Store │ │──────▶│ │ Read Model  │   │         │
│  │  └─────────────┘ │       │ └─────────────┘   │         │
│  │                   │       │                   │         │
│  └───────────────────┘       └───────────────────┘         │
│                                                             │
│  Use when:                                                  │
│  ├── Read and write patterns differ                         │
│  ├── Different scaling needs                                │
│  └── Complex queries required                               │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

---

## 3. Data Management

### 3.1 Database Patterns

| Pattern | Description | Use Case |
|---------|-------------|----------|
| Database per Service | Each service owns its DB | Independence |
| Shared Database | Multiple services share DB | Simplicity |
| CQRS | Separate read/write models | Complex queries |
| Event Sourcing | Store events, not state | Audit trail |

### 3.2 Data Consistency

```
Strong Consistency:
- Every read returns latest write
- Use transactions
- Slower performance

Eventual Consistency:
- Reads may be stale
- Use events for sync
- Better performance
```

### 3.3 Distributed Transactions

```
2PC (Two-Phase Commit):
1. Prepare phase: All participants vote
2. Commit phase: All commit or all rollback

Saga:
1. Execute steps sequentially
2. On failure, execute compensating actions

TCC (Try-Confirm-Cancel):
1. Try: Reserve resources
2. Confirm: Commit if all succeed
3. Cancel: Release if any fails
```

---

## 4. Deployment & Operations

### 4.1 Containerization

```dockerfile
# Multi-stage build
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline
COPY src ./src
RUN mvn package -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

### 4.2 Kubernetes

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
    metadata:
      labels:
        app: account-service
    spec:
      containers:
        - name: account-service
          image: account-service:latest
          ports:
            - containerPort: 8080
          env:
            - name: SPRING_PROFILES_ACTIVE
              value: "kubernetes"
          resources:
            requests:
              memory: "256Mi"
              cpu: "250m"
            limits:
              memory: "512Mi"
              cpu: "500m"
          livenessProbe:
            httpGet:
              path: /actuator/health
              port: 8080
            initialDelaySeconds: 30
            periodSeconds: 10
          readinessProbe:
            httpGet:
              path: /actuator/health
              port: 8080
            initialDelaySeconds: 30
            periodSeconds: 10
```

### 4.3 Monitoring Stack

```
┌─────────────────────────────────────────────────────────────┐
│                    MONITORING STACK                          │
│                                                             │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐  │
│  │Prometheus│  │ Grafana  │  │  Zipkin  │  │   ELK    │  │
│  │(Metrics) │  │(Dashboard│  │(Tracing) │  │  (Logs)  │  │
│  └──────────┘  └──────────┘  └──────────┘  └──────────┘  │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

---

## 5. Best Practices

### 5.1 Design Principles

1. **Design for failure** - Assume everything will fail
2. **Embrace eventual consistency** - Don't fight it
3. **Keep services small** - Easy to understand and deploy
4. **Automate everything** - CI/CD, testing, deployment
5. **Monitor everything** - You can't fix what you can't see

### 5.2 Common Mistakes

| Mistake | Solution |
|---------|----------|
| Distributed monolith | Ensure loose coupling |
| Too many services | Start with fewer, split later |
| Shared database | Database per service |
| Sync everywhere | Use async when possible |
| No monitoring | Implement observability first |

### 5.3 Checklist

- [ ] Service decomposition defined
- [ ] API Gateway configured
- [ ] Service Discovery working
- [ ] Circuit Breakers implemented
- [ ] Event-driven communication
- [ ] Database per service
- [ ] Distributed tracing enabled
- [ ] Centralized logging
- [ ] CI/CD pipeline
- [ ] Monitoring dashboards

---

## Learning Path

```
1. Start with monolith
2. Split into 2-3 services
3. Add API Gateway
4. Implement Service Discovery
5. Add Circuit Breaker
6. Introduce Event Streaming (Kafka)
7. Implement Event Sourcing
8. Apply CQRS
9. Add Distributed Tracing
10. Deploy to Kubernetes
```
