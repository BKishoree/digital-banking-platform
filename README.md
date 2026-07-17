# Digital Banking Platform - Advanced Spring Boot Microservices

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://www.java.com)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-green.svg)](https://spring.io/projects/spring-boot)
[![Spring Cloud](https://img.shields.io/badge/Spring%20Cloud-2023.0-blue.svg)](https://spring.io/projects/spring-cloud)
[![GraphQL](https://img.shields.io/badge/GraphQL-E10098.svg)](https://graphql.org/)
[![Kafka](https://img.shields.io/badge/Apache%20Kafka-231F20.svg)](https://kafka.apache.org/)
[![Docker](https://img.shields.io/badge/Docker-2496ED.svg)](https://www.docker.com/)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)

A production-ready Digital Banking Platform built with Spring Boot 3, featuring Event Sourcing, CQRS, GraphQL, Saga Pattern, and comprehensive Observability stack.

---

## Table of Contents

- [Overview](#overview)
- [Architecture](#architecture)
- [Services](#services)
- [Technology Stack](#technology-stack)
- [Prerequisites](#prerequisites)
- [Quick Start](#quick-start)
- [API Reference](#api-reference)
- [Deployment](#deployment)
- [Monitoring](#monitoring)
- [Contributing](#contributing)

---

## Overview

This project demonstrates advanced microservices patterns for building enterprise-grade financial applications:

| Pattern | Implementation | Purpose |
|---------|---------------|---------|
| **Event Sourcing** | Axon Framework | Complete audit trail, time-travel debugging |
| **CQRS** | Separate read/write models | Optimized queries and writes |
| **Saga Pattern** | Orchestrated sagas | Distributed transaction management |
| **GraphQL** | Spring for GraphQL | Flexible API queries with subscriptions |
| **Circuit Breaker** | Resilience4j | Fault tolerance and graceful degradation |
| **Event Streaming** | Apache Kafka | Asynchronous service communication |
| **Distributed Tracing** | Micrometer + Zipkin | Request flow visualization |
| **Service Discovery** | Netflix Eureka | Dynamic service registration |
| **API Gateway** | Spring Cloud Gateway | Centralized API management |

---

## Architecture

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                              CLIENT LAYER                                   │
│                    (React / Angular / Mobile Applications)                  │
└─────────────────────────────────────────┬───────────────────────────────────┘
                                          │
┌─────────────────────────────────────────▼───────────────────────────────────┐
│                           API GATEWAY                                       │
│                    ┌──────────┬──────────┬──────────┐                      │
│                    │  Rate    │   JWT    │  Route   │                      │
│                    │ Limiting │  Auth    │  Config  │                      │
│                    └──────────┴──────────┴──────────┘                      │
└─────────────────────────────────────────┬───────────────────────────────────┘
                                          │
        ┌─────────────┬─────────────┬─────┴─────┬─────────────┐
        │             │             │           │             │
┌───────▼───────┐ ┌───▼───┐ ┌───────▼───────┐ ┌─▼─────────┐ ┌▼───────────┐
│   Account     │ │Payment│ │  Notification │ │  Fraud    │ │  Audit     │
│   Service     │ │Service│ │   Service     │ │ Detection │ │  Service   │
│   (GraphQL)   │ │(REST) │ │  (WebSocket)  │ │  Service  │ │(Event      │
│               │ │       │ │               │ │           │ │ Sourcing)  │
└───────┬───────┘ └───┬───┘ └───────┬───────┘ └─────┬─────┘ └─────┬──────┘
        │             │             │               │             │
        └─────────────┴─────────────┴───────┬───────┴─────────────┘
                                            │
┌───────────────────────────────────────────▼───────────────────────────────┐
│                    EVENT BUS (Apache Kafka)                                │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐  │
│  │ Account  │  │ Payment  │  │Notifica- │  │  Fraud   │  │  Audit   │  │
│  │ Events   │  │ Events   │  │tion Events│  │ Events   │  │  Events  │  │
│  └──────────┘  └──────────┘  └──────────┘  └──────────┘  └──────────┘  │
└───────────────────────────────────────────────────────────────────────────┘
        │             │             │               │             │
┌───────▼─────────────▼─────────────▼───────────────▼─────────────▼─────────┐
│                      OBSERVABILITY STACK                                   │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐  │
│  │Micrometer│  │  Zipkin  │ │Prometheus│  │ Grafana  │  │  ELK     │  │
│  │ Tracing  │  │ Tracing  │  │ Metrics  │  │Dashboards│  │  Stack   │  │
│  └──────────┘  └──────────┘  └──────────┘  └──────────┘  └──────────┘  │
└───────────────────────────────────────────────────────────────────────────┘
```

---

## Services

| Service | Port | Description | Documentation |
|---------|------|-------------|---------------|
| [Gateway Service](./gateway-service/) | 8080 | API Gateway, Rate Limiting, Auth | [README](./gateway-service/README.md) |
| [Account Service](./account-service/) | 8081 | Account Management (GraphQL) | [README](./account-service/README.md) |
| [Payment Service](./payment-service/) | 8082 | Payment Processing (Saga) | [README](./payment-service/README.md) |
| [Notification Service](./notification-service/) | 8083 | Multi-channel Notifications | [README](./notification-service/README.md) |
| [Fraud Detection](./fraud-detection-service/) | 8084 | Real-time Fraud Analysis | [README](./fraud-detection-service/README.md) |
| [Audit Service](./audit-service/) | 8085 | Compliance & Audit Trail | [README](./audit-service/README.md) |

---

## Technology Stack

### Core Framework
- **Java 21** - Latest LTS with virtual threads
- **Spring Boot 3.2** - Core framework
- **Spring Cloud 2023.0** - Microservices toolkit
- **Spring for GraphQL** - GraphQL implementation
- **Spring Data JPA** - Data access layer

### Event Sourcing & CQRS
- **Axon Framework 4.8** - Event sourcing and CQRS
- **Axon Server** - Event store and message router

### Messaging
- **Apache Kafka** - Event streaming platform
- **Spring Kafka** - Kafka integration

### Observability
- **Micrometer** - Metrics facade
- **Zipkin** - Distributed tracing
- **Prometheus** - Metrics collection
- **Grafana** - Metrics visualization
- **ELK Stack** - Log aggregation

### Resilience
- **Resilience4j** - Circuit breaker, retry, bulkhead
- **Sentinel** - Flow control (alternative)

### Security
- **Spring Security** - Authentication & authorization
- **JWT** - Token-based auth
- **OAuth2** - Authorization framework

### Infrastructure
- **Docker** - Containerization
- **Kubernetes** - Container orchestration
- **Netflix Eureka** - Service discovery
- **Spring Cloud Config** - Configuration management

---

## Prerequisites

### Required Software

```bash
# Java 21
java -version  # Should show 21.x

# Maven 3.9+
mvn -version   # Should show 3.9+

# Docker & Docker Compose
docker --version
docker-compose --version

# Git
git --version
```

### Required Accounts
- **GitHub** - Repository access
- **Docker Hub** - Container registry (optional)

---

## Quick Start

### Option 1: Docker Compose (Recommended)

```bash
# 1. Clone the repository
git clone https://github.com/yourusername/digital-banking-platform.git
cd digital-banking-platform

# 2. Start all infrastructure services
docker-compose up -d zookeeper kafka axon-server postgres-eventstore postgres-query redis

# 3. Wait for infrastructure to be ready (30 seconds)
sleep 30

# 4. Start application services
docker-compose up -d

# 5. Verify all services are running
docker-compose ps
```

### Option 2: Local Development

```bash
# 1. Start infrastructure services only
docker-compose up -d zookeeper kafka axon-server postgres-eventstore postgres-query redis

# 2. Build all services
mvn clean install -DskipTests

# 3. Start services in separate terminals
# Terminal 1 - Service Discovery
cd service-discovery && mvn spring-boot:run

# Terminal 2 - Config Server
cd config-server && mvn spring-boot:run

# Terminal 3 - Gateway
cd gateway-service && mvn spring-boot:run

# Terminal 4 - Account Service
cd account-service && mvn spring-boot:run

# Terminal 5 - Payment Service
cd payment-service && mvn spring-boot:run

# Terminal 6 - Notification Service
cd notification-service && mvn spring-boot:run
```

### Verify Installation

```bash
# Check all services
curl http://localhost:8761    # Eureka Dashboard
curl http://localhost:8080    # Gateway
curl http://localhost:8081/actuator/health  # Account Service
curl http://localhost:9090    # Prometheus
curl http://localhost:3000    # Grafana (admin/admin)
curl http://localhost:9411    # Zipkin
```

---

## API Reference

### GraphQL Endpoint (Account Service via Gateway)

```graphql
# Query - Get account details
query {
  getAccount(id: "account-uuid") {
    id
    accountNumber
    balance
    status
    transactions(first: 5) {
      edges {
        node {
          id
          type
          amount
          timestamp
        }
      }
    }
  }
}

# Mutation - Create account
mutation {
  createAccount(
    accountNumber: "ACC-001"
    ownerId: "user-123"
    initialBalance: 1000.00
  ) {
    id
    accountNumber
    balance
  }
}

# Subscription - Real-time balance updates
subscription {
  balanceUpdates(accountId: "account-uuid") {
    balance
    updatedAt
  }
}
```

### REST Endpoints (Payment Service)

```bash
# Create payment
POST /api/payments
{
  "fromAccountId": "account-uuid-1",
  "toAccountId": "account-uuid-2",
  "amount": 500.00,
  "description": "Transfer"
}

# Get payment status
GET /api/payments/{paymentId}

# Get user payments
GET /api/payments?userId=user-123
```

---

## Deployment

### Docker Deployment

```bash
# Build and start all services
docker-compose up -d --build

# Scale a service
docker-compose up -d --scale payment-service=3

# View logs
docker-compose logs -f account-service
```

### Kubernetes Deployment

```bash
# Apply all configurations
kubectl apply -f kubernetes/

# Check pods
kubectl get pods -n banking

# View logs
kubectl logs -f deployment/account-service -n banking
```

### AWS ECS Deployment

```bash
# Configure AWS CLI
aws configure

# Deploy using ECS CLI
ecs-cli configure --cluster banking-cluster
ecs-cli up --launch-type FARGATE
ecs-cli compose up
```

---

## Monitoring

### Dashboards

| Dashboard | URL | Description |
|-----------|-----|-------------|
| Grafana | http://localhost:3000 | Metrics visualization |
| Prometheus | http://localhost:9090 | Raw metrics |
| Zipkin | http://localhost:9411 | Distributed tracing |
| Kibana | http://localhost:5601 | Log analysis |
| Eureka | http://localhost:8761 | Service registry |
| Axon Server | http://localhost:8024 | Event store |

### Key Metrics

- **Request Rate**: Requests per second per service
- **Error Rate**: Percentage of failed requests
- **Latency**: P50, P95, P99 response times
- **Throughput**: Events processed per second
- **Circuit Breaker State**: Open/Closed/Half-open

---

## Project Structure

```
digital-banking-platform/
├── gateway-service/           # API Gateway
│   ├── src/                   # Source code
│   ├── docs/                  # Service documentation
│   ├── Dockerfile
│   └── README.md
│
├── account-service/           # Account management (GraphQL)
│   ├── src/
│   ├── docs/
│   ├── Dockerfile
│   └── README.md
│
├── payment-service/           # Payment processing (Saga)
│   ├── src/
│   ├── docs/
│   ├── Dockerfile
│   └── README.md
│
├── notification-service/      # Multi-channel notifications
│   ├── src/
│   ├── docs/
│   ├── Dockerfile
│   └── README.md
│
├── fraud-detection-service/   # Fraud detection engine
│   ├── src/
│   ├── docs/
│   ├── Dockerfile
│   └── README.md
│
├── audit-service/             # Audit trail (Event Sourcing)
│   ├── src/
│   ├── docs/
│   ├── Dockerfile
│   └── README.md
│
├── config-server/             # Configuration management
│   └── README.md
│
├── service-discovery/         # Service registry
│   └── README.md
│
├── docs/                      # Project-wide documentation
│   ├── architecture/          # System architecture
│   ├── concepts/              # Concept explanations
│   ├── deployment/            # Deployment guides
│   └── api/                   # API documentation
│
├── monitoring/                # Observability configs
│   ├── prometheus/
│   ├── grafana/
│   └── logstash/
│
├── kubernetes/                # K8s deployment
│   ├── deployments/
│   ├── services/
│   └── configmaps/
│
├── deployment/                # Deployment approaches
│   ├── docker/
│   ├── kubernetes/
│   ├── aws/
│   └── azure/
│
├── docker-compose.yml
├── pom.xml
├── .gitignore
├── LICENSE
└── README.md
```

---

## Documentation

| Document | Location | Description |
|----------|----------|-------------|
| Architecture Overview | [docs/architecture/](./docs/architecture/) | System design and patterns |
| Concept Explanations | [docs/concepts/](./docs/concepts/) | Detailed pattern explanations |
| Deployment Guide | [docs/deployment/](./docs/deployment/) | Multiple deployment approaches |
| API Documentation | [docs/api/](./docs/api/) | REST and GraphQL API specs |
| Service Documentation | `*/docs/` | Individual service docs |

---

## Contributing

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

---

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

---

## Support

- **Issues**: [GitHub Issues](https://github.com/yourusername/digital-banking-platform/issues)
- **Documentation**: [Wiki](https://github.com/yourusername/digital-banking-platform/wiki)
- **Contact**: your.email@example.com
