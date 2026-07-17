# Notification Service Documentation

## Overview

The Notification Service handles multi-channel notification delivery.

## Design Decisions

### Why WebSocket?

- Real-time updates to clients
- No polling required
- Bidirectional communication
- STOMP protocol for messaging

### Why Multiple Channels?

- Users have different preferences
- Critical alerts need multiple channels
- Redundancy for important notifications

## Channels

| Channel | Use Case | Latency |
|---------|----------|---------|
| WebSocket | Real-time UI updates | < 100ms |
| Email | Non-urgent notifications | < 5s |
| SMS | Critical alerts | < 3s |
| Push | Mobile notifications | < 2s |

## WebSocket Design

### STOMP Protocol

- `/topic/*` - Broadcast to all subscribers
- `/queue/*` - Point-to-point messaging
- `/user/*` - User-specific messages

### Connection Management

- Heartbeat every 30 seconds
- Automatic reconnection
- Session persistence with Redis

## Template System

### Email Templates

```html
<!-- payment-success.html -->
<html>
<body>
  <h1>Payment Successful</h1>
  <p>Your payment of {{amount}} has been processed.</p>
  <p>Transaction ID: {{transactionId}}</p>
</body>
</html>
```

## Retry Logic

```yaml
notification:
  retry:
    max-attempts: 3
    delay: 1000ms
    multiplier: 2
```

## Monitoring

- **Delivery Rate**: Success/failure per channel
- **Latency**: Time to deliver
- **Queue Depth**: Pending notifications
