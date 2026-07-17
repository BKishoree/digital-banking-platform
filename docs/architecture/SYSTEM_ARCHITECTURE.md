# System Architecture Document

## Executive Summary

The Digital Banking Platform is a cloud-native, microservices-based architecture designed for high availability, scalability, and compliance with financial regulations. This document outlines the system architecture, design decisions, and implementation strategies.

---

## Table of Contents

1. [Architecture Overview](#architecture-overview)
2. [Design Principles](#design-principles)
3. [Service Architecture](#service-architecture)
4. [Data Architecture](#data-architecture)
5. [Communication Patterns](#communication-patterns)
6. [Security Architecture](#security-architecture)
7. [Deployment Architecture](#deployment-architecture)
8. [Observability Architecture](#observability-architecture)
9. [Disaster Recovery](#disaster-recovery)
10. [Scalability Considerations](#scalability-considerations)

---

## Architecture Overview

### High-Level Architecture Diagram

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                              CLIENT LAYER                                   │
│                                                                             │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐      │
│  │  Web App    │  │  Mobile App │  │  Admin App  │  │  Partner    │      │
│  │  (React)    │  │  (React     │  │  (Angular)  │  │  API        │      │
│  │             │  │   Native)   │  │             │  │             │      │
│  └──────┬──────┘  └──────┬──────┘  └──────┬──────┘  └──────┬──────┘      │
│         │                │                │                │              │
└─────────┼────────────────┼────────────────┼────────────────┼──────────────┘
          │                │                │                │
          ▼                ▼                ▼                ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│                           EDGE LAYER                                        │
│                                                                             │
│  ┌─────────────────────────────────────────────────────────────────────┐   │
│  │                    CDN / WAF / DDoS Protection                     │   │
│  │                    (CloudFront / AWS WAF)                          │   │
│  └─────────────────────────────────────────────────────────────────────┘   │
│                                                                             │
│  ┌─────────────────────────────────────────────────────────────────────┐   │
│  │                    Load Balancer (ALB/NLB)                         │   │
│  │                    SSL Termination                                 │   │
│  │                    Path-based Routing                              │   │
│  └─────────────────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────┬───────────────────────────────────┘
                                          │
┌─────────────────────────────────────────▼───────────────────────────────────┐
│                         API GATEWAY LAYER                                   │
│                                                                             │
│  ┌─────────────────────────────────────────────────────────────────────┐   │
│  │                    Spring Cloud Gateway                            │   │
│  │                                                                     │   │
│  │  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐         │   │
│  │  │  Rate    │  │   JWT    │  │  Route   │  │  Circuit │         │   │
│  │  │ Limiting │  │  Auth    │  │  Config  │  │ Breaker  │         │   │
│  │  └──────────┘  └──────────┘  └──────────┘  └──────────┘         │   │
│  └─────────────────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────┬───────────────────────────────────┘
                                          │
┌─────────────────────────────────────────▼───────────────────────────────────┐
│                         SERVICE LAYER                                       │
│                                                                             │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐      │
│  │   Account   │  │   Payment   │  │Notification │  │   Fraud     │      │
│  │   Service   │  │   Service   │  │  Service    │  │  Detection  │      │
│  │  (GraphQL)  │  │   (REST)    │  │ (WebSocket) │  │  Service    │      │
│  └──────┬──────┘  └──────┬──────┘  └──────┬──────┘  └──────┬──────┘      │
│         │                │                │                │              │
│  ┌──────┴──────┐  ┌──────┴──────┐  ┌──────┴──────┐  ┌──────┴──────┐      │
│  │   Audit     │  │   Config    │  │  Service    │  │  Axon       │      │
│  │   Service   │  │   Server    │  │  Discovery  │  │  Server     │      │
│  └──────┬──────┘  └──────┬──────┘  └──────┬──────┘  └──────┬──────┘      │
│         │                │                │                │              │
└─────────┼────────────────┼────────────────┼────────────────┼──────────────┘
          │                │                │                │
          ▼                ▼                ▼                ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│                         DATA LAYER                                          │
│                                                                             │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐      │
│  │PostgreSQL   │  │PostgreSQL   │  │   Redis     │  │   Kafka     │      │
│  │(Event Store)│  │(Query DB)   │  │  (Cache)    │  │  (Events)   │      │
│  └─────────────┘  └─────────────┘  └─────────────┘  └─────────────┘      │
│                                                                             │
└─────────────────────────────────────────────────────────────────────────────┘
          │                │                │                │
          ▼                ▼                ▼                ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│                    OBSERVABILITY LAYER                                       │
│                                                                             │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐      │
│  │  Micrometer │  │   Zipkin    │  │ Prometheus  │  │   Grafana   │      │
│  │  (Tracing)  │  │  (Traces)   │  │ (Metrics)   │  │ (Dashboards)│      │
│  └─────────────┘  └─────────────┘  └─────────────┘  └─────────────┘      │
│                                                                             │
│  ┌─────────────┐  ┌─────────────┐                                          │
│  │  ELK Stack  │  │  Alerting   │                                          │
│  │  (Logs)     │  │  (PagerDuty)│                                          │
│  └─────────────┘  └─────────────┘                                          │
│                                                                             │
└─────────────────────────────────────────────────────────────────────────────┘
```

---

## Design Principles

### 1. Domain-Driven Design (DDD)

Each microservice is organized around a business domain:

```
Account Domain          Payment Domain         Notification Domain
├── Account Aggregate   ├── Payment Aggregate  ├── Notification Aggregate
├── Account Events      ├── Payment Events     ├── Notification Events
├── Account Commands    ├── Payment Commands   ├── Notification Commands
└── Account Queries     ├── Payment Queries    └── Notification Queries
```

### 2. Single Responsibility

Each service has one clear purpose:

| Service | Responsibility |
|---------|---------------|
| Account Service | Account lifecycle, balances, ownership |
| Payment Service | Transfer initiation, processing, status |
| Notification Service | Multi-channel notification delivery |
| Fraud Detection | Transaction analysis, risk scoring |
| Audit Service | Compliance trail, regulatory reporting |

### 3. Event-Driven Architecture

Services communicate through events, not direct calls:

```
Account Service ──publishes──▶ AccountCreatedEvent ──consumed by──▶ Notification Service
                                                          │
                                                          ├── consumed by──▶ Audit Service
                                                          │
                                                          └── consumed by──▶ Fraud Detection
```

### 4. CQRS (Command Query Responsibility Segregation)

Separate read and write models:

```
Write Model (Commands)              Read Model (Queries)
├── Event Store                     ├── PostgreSQL Read DB
├── Append-only                     ├── Denormalized views
├── Business rules                  ├── Optimized for queries
└── Eventually consistent           └── Eventually consistent
```

### 5. Event Sourcing

Complete audit trail through event replay:

```
Current State = Replay all events from beginning

Event 1: AccountCreated      → balance = $0
Event 2: MoneyDeposited      → balance = $1000
Event 3: MoneyWithdrawn      → balance = $800
Event 4: MoneyDeposited      → balance = $1500
Current Balance = $1500
```

---

## Service Architecture

### Account Service

```
┌─────────────────────────────────────────────────────────────┐
│                    ACCOUNT SERVICE                          │
│                                                             │
│  ┌─────────────────────────────────────────────────────┐   │
│  │                  GraphQL Layer                      │   │
│  │  ┌──────────┐  ┌──────────┐  ┌──────────┐         │   │
│  │  │ Queries  │  │Mutations │  │Subscript.│         │   │
│  │  └──────────┘  └──────────┘  └──────────┘         │   │
│  └─────────────────────────────────────────────────────┘   │
│                          │                                  │
│  ┌─────────────────────────────────────────────────────┐   │
│  │               Domain Layer (Axon)                   │   │
│  │  ┌──────────┐  ┌──────────┐  ┌──────────┐         │   │
│  │  │Aggregate │  │ Commands │  │  Events  │         │   │
│  │  └──────────┘  └──────────┘  └──────────┘         │   │
│  └─────────────────────────────────────────────────────┘   │
│                          │                                  │
│  ┌─────────────────────────────────────────────────────┐   │
│  │              Data Access Layer                      │   │
│  │  ┌──────────┐  ┌──────────┐  ┌──────────┐         │   │
│  │  │Event Store│ │Read Model │  │ Projections│        │   │
│  │  │(Axon)    │  │(JPA)     │  │           │         │   │
│  │  └──────────┘  └──────────┘  └──────────┘         │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

### Payment Service (Saga Pattern)

```
┌─────────────────────────────────────────────────────────────┐
│                    PAYMENT SERVICE                          │
│                                                             │
│  ┌─────────────────────────────────────────────────────┐   │
│  │              Payment Saga Orchestrator               │   │
│  │                                                     │   │
│  │  Step 1: ValidateAccount ──▶ Step 2: DebitAccount   │   │
│  │                                   │                 │   │
│  │                                   ▼                 │   │
│  │  Step 4: CompletePayment ◀── Step 3: CreditAccount  │   │
│  │                                                     │   │
│  │  Compensation: ReverseDebit on failure              │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                             │
│  ┌─────────────────────────────────────────────────────┐   │
│  │              Event Handlers                         │   │
│  │  ┌──────────┐  ┌──────────┐  ┌──────────┐         │   │
│  │  │Payment   │  │Account   │  │Notification│        │   │
│  │  │Events    │  │Events    │  │Events     │         │   │
│  │  └──────────┘  └──────────┘  └──────────┘         │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

### Notification Service

```
┌─────────────────────────────────────────────────────────────┐
│                 NOTIFICATION SERVICE                        │
│                                                             │
│  ┌─────────────────────────────────────────────────────┐   │
│  │              Channel Adapters                       │   │
│  │  ┌──────────┐  ┌──────────┐  ┌──────────┐         │   │
│  │  │  Email   │  │   SMS    │  │   Push   │         │   │
│  │  │ (SMTP)   │  │ (Twilio) │  │  (FCM)   │         │   │
│  │  └──────────┘  └──────────┘  └──────────┘         │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                             │
│  ┌─────────────────────────────────────────────────────┐   │
│  │              WebSocket Handler                       │   │
│  │  ┌──────────┐  ┌──────────┐  ┌──────────┐         │   │
│  │  │ STOMP    │  │ Topic    │  │ Queue    │         │   │
│  │  │ Protocol │  │ (Broadcast)│ │ (Per-user)│        │   │
│  │  └──────────┘  └──────────┘  └──────────┘         │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                             │
│  ┌─────────────────────────────────────────────────────┐   │
│  │              Template Engine                        │   │
│  │  ┌──────────┐  ┌──────────┐  ┌──────────┐         │   │
│  │  │Thymeleaf │  │ HTML     │  │ Text     │         │   │
│  │  │          │  │ Templates│  │ Templates│         │   │
│  │  └──────────┘  └──────────┘  └──────────┘         │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

### Fraud Detection Service

```
┌─────────────────────────────────────────────────────────────┐
│               FRAUD DETECTION SERVICE                       │
│                                                             │
│  ┌─────────────────────────────────────────────────────┐   │
│  │              Analysis Engine                        │   │
│  │  ┌──────────┐  ┌──────────┐  ┌──────────┐         │   │
│  │  │  Rule    │  │   ML     │  │Velocity  │         │   │
│  │  │  Engine  │  │  Model   │  │  Check   │         │   │
│  │  └──────────┘  └──────────┘  └──────────┘         │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                             │
│  ┌─────────────────────────────────────────────────────┐   │
│  │              Risk Scoring                           │   │
│  │  ┌──────────┐  ┌──────────┐  ┌──────────┐         │   │
│  │  │Geolocation│ │  Amount  │  │  Time    │         │   │
│  │  │ Analysis │  │ Analysis │  │ Analysis │         │   │
│  │  └──────────┘  └──────────┘  └──────────┘         │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                             │
│  ┌─────────────────────────────────────────────────────┐   │
│  │              Response Actions                        │   │
│  │  ┌──────────┐  ┌──────────┐  ┌──────────┐         │   │
│  │  │  Block   │  │  Alert   │  │  Review  │         │   │
│  │  │Transaction│ │  Fraud   │  │  Queue   │         │   │
│  │  └──────────┘  └──────────┘  └──────────┘         │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

---

## Data Architecture

### Event Store Schema

```sql
-- Domain Events (immutable, append-only)
CREATE TABLE domain_event_entry (
    global_index BIGSERIAL PRIMARY KEY,
    event_id VARCHAR(255) NOT NULL,
    aggregate_identifier VARCHAR(255) NOT NULL,
    sequence_number BIGINT NOT NULL,
    payload_type VARCHAR(255) NOT NULL,
    payload BYTEA NOT NULL,
    metadata BYTEA,
    time_stamp VARCHAR(255) NOT NULL,
    UNIQUE(aggregate_identifier, sequence_number)
);
```

### Read Model Schema

```sql
-- Denormalized for fast reads
CREATE TABLE account_summary (
    id UUID PRIMARY KEY,
    account_number VARCHAR(20) UNIQUE NOT NULL,
    owner_id VARCHAR(255) NOT NULL,
    balance DECIMAL(19,4) NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);
```

### Data Flow

```
Write Path:
  Client ──▶ Command ──▶ Aggregate ──▶ Event ──▶ Event Store
                                                    │
                                                    ▼
                                               Kafka Topic
                                                    │
                                                    ▼
                                               Read Model

Read Path:
  Client ──▶ Query ──▶ Read Model ──▶ Response
```

---

## Communication Patterns

### Synchronous (REST/GraphQL)

```
┌─────────────┐     HTTP/gRPC      ┌─────────────┐
│   Client    │ ◀─────────────────▶ │   Service   │
└─────────────┘                     └─────────────┘

Use cases:
- Real-time queries
- Simple CRUD operations
- Service-to-service calls (with circuit breaker)
```

### Asynchronous (Kafka)

```
┌─────────────┐    Publish Event   ┌─────────────┐
│  Producer   │ ─────────────────▶ │ Kafka Topic │
└─────────────┘                    └──────┬──────┘
                                          │
                            ┌─────────────┼─────────────┐
                            ▼             ▼             ▼
                     ┌──────────┐  ┌──────────┐  ┌──────────┐
                     │Consumer 1│  │Consumer 2│  │Consumer 3│
                     └──────────┘  └──────────┘  └──────────┘

Use cases:
- Event-driven workflows
- Cross-service communication
- Audit logging
- Notification triggers
```

### Saga Pattern (Distributed Transactions)

```
┌─────────────────────────────────────────────────────────────┐
│                    Payment Saga                              │
│                                                             │
│  Orchestrator                                               │
│  ┌─────────────────────────────────────────────────────┐   │
│  │                                                     │   │
│  │  1. ValidateAccount ──▶ 2. DebitAccount             │   │
│  │         │                      │                    │   │
│  │         ▼                      ▼                    │   │
│  │    [Success]              [Success]                 │   │
│  │         │                      │                    │   │
│  │         ▼                      ▼                    │   │
│  │  3. CreditAccount ──▶ 4. CompletePayment            │   │
│  │         │                                           │   │
│  │         ▼                                           │   │
│  │    [Failure] ──▶ Compensating Actions               │   │
│  │                                                     │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

---

## Security Architecture

### Authentication Flow

```
┌─────────────┐                    ┌─────────────┐
│   Client    │                    │   Gateway   │
└──────┬──────┘                    └──────┬──────┘
       │                                  │
       │  1. Login (credentials)          │
       │ ─────────────────────────────▶   │
       │                                  │
       │  2. JWT Token                    │
       │ ◀─────────────────────────────   │
       │                                  │
       │  3. API Request + JWT            │
       │ ─────────────────────────────▶   │
       │                                  │
       │                          4. Validate JWT
       │                                  │
       │                          5. Forward to Service
       │                                  │
       │  6. Response                     │
       │ ◀─────────────────────────────   │
```

### JWT Token Structure

```json
{
  "header": {
    "alg": "RS256",
    "typ": "JWT"
  },
  "payload": {
    "sub": "user-123",
    "iss": "digital-banking",
    "exp": 1704067200,
    "iat": 1704063600,
    "roles": ["ROLE_USER", "ROLE_CUSTOMER"],
    "permissions": ["read:account", "write:payment"]
  }
}
```

### Security Layers

```
Layer 1: WAF/DDoS Protection (CloudFront)
    │
    ▼
Layer 2: SSL Termination (Load Balancer)
    │
    ▼
Layer 3: JWT Authentication (Gateway)
    │
    ▼
Layer 4: Rate Limiting (Gateway)
    │
    ▼
Layer 5: Authorization (Service Level)
    │
    ▼
Layer 6: Data Encryption (At Rest + In Transit)
```

---

## Deployment Architecture

### Kubernetes Deployment

```
┌─────────────────────────────────────────────────────────────┐
│                    Kubernetes Cluster                        │
│                                                             │
│  ┌─────────────────────────────────────────────────────┐   │
│  │              Ingress Controller                     │   │
│  │              (NGINX / AWS ALB)                      │   │
│  └─────────────────────────────────────────────────────┘   │
│                          │                                  │
│  ┌─────────────────────────────────────────────────────┐   │
│  │              Namespace: banking                     │   │
│  │                                                     │   │
│  │  ┌──────────┐  ┌──────────┐  ┌──────────┐         │   │
│  │  │ Gateway  │  │ Account  │  │ Payment  │         │   │
│  │  │ (2 pods) │  │ (3 pods) │  │ (3 pods) │         │   │
│  │  └──────────┘  └──────────┘  └──────────┘         │   │
│  │                                                     │   │
│  │  ┌──────────┐  ┌──────────┐  ┌──────────┐         │   │
│  │  │Notificat.│  │  Fraud   │  │  Audit   │         │   │
│  │  │ (2 pods) │  │ (2 pods) │  │ (2 pods) │         │   │
│  │  └──────────┘  └──────────┘  └──────────┘         │   │
│  │                                                     │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                             │
│  ┌─────────────────────────────────────────────────────┐   │
│  │              Namespace: infrastructure              │   │
│  │                                                     │   │
│  │  ┌──────────┐  ┌──────────┐  ┌──────────┐         │   │
│  │  │  Kafka   │  │ Postgres │  │  Redis   │         │   │
│  │  │(3 broker)│  │ (2 node) │  │ (3 node) │         │   │
│  │  └──────────┘  └──────────┘  └──────────┘         │   │
│  │                                                     │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                             │
│  ┌─────────────────────────────────────────────────────┐   │
│  │              Namespace: monitoring                  │   │
│  │                                                     │   │
│  │  ┌──────────┐  ┌──────────┐  ┌──────────┐         │   │
│  │  │Prometheus│  │ Grafana  │  │  Zipkin  │         │   │
│  │  └──────────┘  └──────────┘  └──────────┘         │   │
│  │                                                     │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

### AWS Deployment

```
┌─────────────────────────────────────────────────────────────┐
│                        AWS Cloud                            │
│                                                             │
│  ┌─────────────────────────────────────────────────────┐   │
│  │              VPC (10.0.0.0/16)                     │   │
│  │                                                     │   │
│  │  ┌─────────────────────────────────────────────┐   │   │
│  │  │           Public Subnets                    │   │   │
│  │  │  ┌──────────┐  ┌──────────┐  ┌──────────┐ │   │   │
│  │  │  │   ALB    │  │  NAT GW  │  │  Bastion │ │   │   │
│  │  │  └──────────┘  └──────────┘  └──────────┘ │   │   │
│  │  └─────────────────────────────────────────────┘   │   │
│  │                                                     │   │
│  │  ┌─────────────────────────────────────────────┐   │   │
│  │  │           Private Subnets                   │   │   │
│  │  │  ┌──────────┐  ┌──────────┐  ┌──────────┐ │   │   │
│  │  │  │   ECS    │  │   RDS    │  │   ElastiC │ │   │   │
│  │  │  │  Fargate │  │ Postgres │  │   Redis   │ │   │   │
│  │  │  └──────────┘  └──────────┘  └──────────┘ │   │   │
│  │  └─────────────────────────────────────────────┘   │   │
│  │                                                     │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                             │
│  ┌─────────────────────────────────────────────────────┐   │
│  │              AWS Services                           │   │
│  │  ┌──────────┐  ┌──────────┐  ┌──────────┐         │   │
│  │  │  ECR     │  │ MSK      │  │CloudWatch│         │   │
│  │  │(Registry)│  │ (Kafka)  │  │ (Logs)   │         │   │
│  │  └──────────┘  └──────────┘  └──────────┘         │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

---

## Observability Architecture

### Three Pillars

```
┌─────────────────────────────────────────────────────────────┐
│                    OBSERVABILITY                            │
│                                                             │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐        │
│  │    LOGS     │  │   METRICS   │  │   TRACES    │        │
│  │             │  │             │  │             │        │
│  │ What        │  │ How much    │  │ Where       │        │
│  │ happened?   │  │ how fast?   │  │ time went?  │        │
│  │             │  │             │  │             │        │
│  │ ELK Stack   │  │ Prometheus  │  │ Zipkin      │        │
│  │ Logstash    │  │ + Grafana   │  │ + Jaeger    │        │
│  │ Kibana      │  │             │  │             │        │
│  └─────────────┘  └─────────────┘  └─────────────┘        │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

### Distributed Tracing Flow

```
Request: POST /api/payments

Trace ID: abc-123-def-456

┌─────────────────────────────────────────────────────────────┐
│ Gateway (2ms)                                              │
│ ├─ Span 1: Authentication (1ms)                            │
│ ├─ Span 2: Rate Limiting (0.5ms)                          │
│ └─ Span 3: Routing (0.5ms)                                │
│                                                             │
│   └─▶ Account Service (15ms)                               │
│       ├─ Span 4: Validate Account (5ms)                    │
│       └─ Span 5: Check Balance (10ms)                      │
│                                                             │
│         └─▶ Payment Service (45ms)                         │
│             ├─ Span 6: Saga Orchestration (5ms)            │
│             ├─ Span 7: Debit Account (15ms)                │
│             ├─ Span 8: Credit Account (15ms)               │
│             └─ Span 9: Publish Event (10ms)                │
│                                                             │
│           └─▶ Kafka (3ms)                                  │
│               └─ Span 10: Publish to Topic (3ms)           │
│                                                             │
│             └─▶ Notification Service (20ms)                │
│                 ├─ Span 11: Email (10ms)                   │
│                 └─ Span 12: WebSocket (10ms)               │
│                                                             │
│ Total: 85ms                                                 │
│ Bottleneck: Payment Service (45ms = 53% of total)          │
└─────────────────────────────────────────────────────────────┘
```

### Metrics Collection

```
Application Metrics:
  - http.server.requests (count, timer)
  - jvm.memory.used
  - jvm.gc.pause
  - hikaricp.connections.active

Business Metrics:
  - payments.initiated
  - payments.completed
  - payments.failed
  - fraud.detections
  - notifications.sent

Infrastructure Metrics:
  - kafka_consumergroup_lag
  - postgres_connections_active
  - redis_memory_used
```

---

## Disaster Recovery

### Recovery Strategies

| Scenario | RTO | RPO | Strategy |
|----------|-----|-----|----------|
| Single service failure | < 1 min | 0 | Auto-restart, circuit breaker |
| Database failure | < 5 min | < 1 min | Read replica promotion |
| Kafka broker failure | < 2 min | 0 | Multi-broker replication |
| Region failure | < 1 hour | < 5 min | Cross-region failover |

### Backup Strategy

```
Event Store:
  - Continuous WAL archiving
  - Daily full backup
  - Retention: 30 days

Read Database:
  - hourly snapshots
  - Daily backups to S3
  - Retention: 90 days

Configuration:
  - Git-based (version controlled)
  - Config Server backup
```

---

## Scalability Considerations

### Horizontal Scaling

```
Service Scaling:
  Gateway: 2-10 pods (CPU-based)
  Account: 2-10 pods (CPU-based)
  Payment: 2-20 pods (queue depth-based)
  Notification: 2-20 pods (pending messages)

Database Scaling:
  Read replicas for queries
  Connection pooling (HikariCP)
  Query optimization

Kafka Scaling:
  Partition-based parallelism
  Consumer group scaling
  Broker additions
```

### Performance Targets

| Metric | Target | Measurement |
|--------|--------|-------------|
| Response Time (P50) | < 100ms | Prometheus |
| Response Time (P99) | < 500ms | Prometheus |
| Error Rate | < 0.1% | Prometheus |
| Availability | 99.95% | Uptime monitoring |
| Throughput | 1000 TPS | Load testing |

---

## Conclusion

This architecture provides:

1. **Scalability**: Independent service scaling
2. **Resilience**: Circuit breakers, retries, fallbacks
3. **Auditability**: Complete event sourcing
4. **Observability**: Comprehensive monitoring
5. **Security**: Multi-layer protection
6. **Flexibility**: GraphQL + REST + WebSocket

The system is designed to handle enterprise-grade banking requirements while maintaining development agility and operational excellence.
