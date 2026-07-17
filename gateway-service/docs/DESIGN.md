# Gateway Service Documentation

## Overview

The Gateway Service is the single entry point for all client requests to the Digital Banking Platform.

## Responsibilities

1. **Request Routing**: Route requests to appropriate microservices
2. **Authentication**: Validate JWT tokens
3. **Rate Limiting**: Prevent API abuse
4. **Circuit Breaking**: Handle downstream service failures
5. **SSL Termination**: Handle HTTPS
6. **Logging**: Centralized request logging

## Design Decisions

### Why Spring Cloud Gateway?

- Reactive (Netty-based) for high throughput
- Spring ecosystem integration
- Built-in support for circuit breakers, rate limiting
- WebSocket support

### Rate Limiting Strategy

- **Algorithm**: Token Bucket
- **Storage**: Redis
- **Limits**: 10 requests/second, burst of 20
- **Key**: User ID (from JWT)

### Circuit Breaker Configuration

```yaml
resilience4j:
  circuitbreaker:
    instances:
      accountService:
        slidingWindowSize: 10
        failureRateThreshold: 50
        waitDurationInOpenState: 30s
        permittedNumberOfCallsInHalfOpenState: 3
```

## Request Flow

```
Client Request
    │
    ▼
┌─────────────┐
│   Gateway   │
├─────────────┤
│ 1. SSL      │
│ 2. Auth     │
│ 3. Rate     │
│ 4. Route    │
└──────┬──────┘
       │
       ▼
┌─────────────┐
│  Service    │
└─────────────┘
```

## Monitoring

- **Metrics**: Request count, latency, error rate
- **Tracing**: Distributed tracing with Zipkin
- **Health**: `/actuator/health`
- **Prometheus**: `/actuator/prometheus`

## Troubleshooting

### Common Issues

| Issue | Cause | Solution |
|-------|-------|----------|
| 429 Too Many Requests | Rate limit exceeded | Wait or increase limit |
| 503 Service Unavailable | Circuit breaker open | Wait for reset |
| 504 Gateway Timeout | Downstream timeout | Check service health |
