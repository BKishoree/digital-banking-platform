# Gateway Service

## Overview

The Gateway Service is the single entry point for all client requests. It handles authentication, rate limiting, routing, and circuit breaking.

## Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                    API GATEWAY                              │
│                                                             │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐  │
│  │  Rate    │  │   JWT    │  │  Route   │  │  Circuit │  │
│  │ Limiting │  │  Auth    │  │  Config  │  │ Breaker  │  │
│  └──────────┘  └──────────┘  └──────────┘  └──────────┘  │
│                                                             │
└─────────────────────────────────────────┬───────────────────┘
                                          │
        ┌─────────────┬─────────────┬─────┘
        │             │             │
   Account Service  Payment  Notification Service
```

## Features

- **JWT Authentication**: Validates tokens on every request
- **Rate Limiting**: Prevents abuse with Redis-based rate limiting
- **Circuit Breaking**: Fails fast when downstream services are down
- **Retry Logic**: Automatic retries for transient failures
- **SSL Termination**: Handles HTTPS at the gateway
- **Request Transformation**: Adds headers, modifies requests

## Tech Stack

- Spring Cloud Gateway
- Spring Security
- Resilience4j
- Redis (for rate limiting)

## Configuration

### application.yml

```yaml
server:
  port: 8080

spring:
  cloud:
    gateway:
      routes:
        - id: account-service
          uri: lb://account-service
          predicates:
            - Path=/graphql/account/**
          filters:
            - name: CircuitBreaker
              args:
                name: accountService
                fallbackUri: forward:/fallback/account
            - name: RequestRateLimiter
              args:
                redis-rate-limiter:
                  replenishRate: 10
                  burstCapacity: 20

resilience4j:
  circuitbreaker:
    instances:
      accountService:
        slidingWindowSize: 10
        failureRateThreshold: 50
        waitDurationInOpenState: 30s
```

## API Routes

| Route | Target Service | Description |
|-------|---------------|-------------|
| `/graphql/account/**` | Account Service | Account GraphQL API |
| `/api/payments/**` | Payment Service | Payment REST API |
| `/ws/notifications/**` | Notification Service | WebSocket connections |
| `/actuator/**` | Gateway | Health checks |

## Running Locally

```bash
# Build
mvn clean package

# Run
mvn spring-boot:run

# Or with Docker
docker-compose up -d gateway-service
```

## Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `SERVER_PORT` | Server port | 8080 |
| `EUREKA_CLIENT_SERVICEURL_DEFAULTZONE` | Eureka URL | http://localhost:8761/eureka/ |
| `SPRING_REDIS_HOST` | Redis host | localhost |
| `SPRING_REDIS_PORT` | Redis port | 6379 |

## Health Check

```bash
curl http://localhost:8080/actuator/health
```

## Logs

```bash
# View logs
docker-compose logs -f gateway-service

# Or locally
tail -f logs/gateway-service.log
```
