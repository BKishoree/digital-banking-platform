# Service Discovery

## Overview

The Service Discovery service provides dynamic service registration and lookup using Netflix Eureka.

## Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                   SERVICE DISCOVERY                         │
│                     (Netflix Eureka)                        │
│                                                             │
│  ┌─────────────────────────────────────────────────────┐   │
│  │              Service Registry                        │   │
│  │                                                     │   │
│  │  ┌─────────────────────────────────────────────┐   │   │
│  │  │  Registered Services                        │   │   │
│  │  │  ├── GATEWAY-SERVICE    (10.0.0.1:8080)     │   │   │
│  │  │  ├── ACCOUNT-SERVICE    (10.0.0.2:8081)     │   │   │
│  │  │  ├── PAYMENT-SERVICE    (10.0.0.3:8082)     │   │   │
│  │  │  ├── NOTIFICATION-SERVICE(10.0.0.4:8083)    │   │   │
│  │  │  ├── FRAUD-SERVICE      (10.0.0.5:8084)     │   │   │
│  │  │  └── AUDIT-SERVICE      (10.0.0.6:8085)     │   │   │
│  │  └─────────────────────────────────────────────┘   │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                             │
│  ┌─────────────────────────────────────────────────────┐   │
│  │              Features                               │   │
│  │  ┌──────────┐  ┌──────────┐  ┌──────────┐         │   │
│  │  │Service   │  │ Health   │  │  Load    │         │   │
│  │  │Discovery │  │  Check   │  │ Balancing│         │   │
│  │  └──────────┘  └──────────┘  └──────────┘         │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

## Features

- **Service Registration**: Services register on startup
- **Service Discovery**: Find services by name
- **Health Checks**: Monitor service health
- **Load Balancing**: Distribute traffic across instances
- **Failover**: Handle service failures gracefully

## Tech Stack

- Spring Boot 3.2
- Netflix Eureka

## Eureka Dashboard

Access the dashboard at: http://localhost:8761

Default credentials:
- Username: admin
- Password: admin

## Running Locally

```bash
# Build
mvn clean package

# Run
mvn spring-boot:run

# Or with Docker
docker-compose up -d service-discovery
```

## Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `SERVER_PORT` | Server port | 8761 |
| `EUREKA_CLIENT_FETCHREGISTRY` | Fetch registry | false |
| `EUREKA_SERVER_ENABLESELFPRESERVATION` | Self-preservation | false |

## Health Check

```bash
curl http://localhost:8761/actuator/health
```

## Client Configuration

Services register with Eureka using:

```yaml
eureka:
  client:
    service-url:
      defaultzone: http://service-discovery:8761/eureka/
  instance:
    prefer-ip-address: true
```
