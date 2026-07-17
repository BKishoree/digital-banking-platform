# Notification Service

## Overview

The Notification Service handles multi-channel notification delivery including Email, SMS, Push notifications, and real-time WebSocket updates.

## Architecture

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
└─────────────────────────────────────────────────────────────┘
```

## Features

- **Multi-channel**: Email, SMS, Push, WebSocket
- **Async Processing**: Non-blocking notification delivery
- **Template Engine**: Customizable notification templates
- **Retry Logic**: Automatic retries for failed deliveries
- **Delivery Tracking**: Status tracking for each notification

## Tech Stack

- Spring Boot 3.2
- Spring WebSocket (STOMP)
- Spring Kafka
- Redis (for WebSocket sessions)
- Thymeleaf (templates)

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/notifications` | Send notification |
| GET | `/api/notifications/{id}` | Get notification status |
| GET | `/api/notifications/user/{userId}` | Get user notifications |

## WebSocket Connection

```javascript
// Connect
const socket = new SockJS('http://localhost:8083/ws/notifications');
const stompClient = Stomp.over(socket);

stompClient.connect({}, (frame) => {
  // Subscribe to user queue
  stompClient.subscribe('/user/queue/notifications', (message) => {
    const notification = JSON.parse(message.body);
    console.log('Notification:', notification);
  });

  // Subscribe to topic
  stompClient.subscribe('/topic/transactions', (update) => {
    console.log('Transaction update:', update);
  });
});
```

## Notification Types

| Type | Description |
|------|-------------|
| `PAYMENT_SUCCESS` | Payment completed successfully |
| `PAYMENT_FAILED` | Payment failed |
| `FRAUD_ALERT` | Suspicious activity detected |
| `ACCOUNT_UPDATE` | Account status changed |
| `WELCOME` | Welcome new user |

## Configuration

### application.yml

```yaml
server:
  port: 8083

spring:
  kafka:
    bootstrap-servers: localhost:9092
  redis:
    host: localhost
    port: 6379

notification:
  email:
    host: smtp.gmail.com
    port: 587
    username: ${EMAIL_USERNAME}
    password: ${EMAIL_PASSWORD}
  sms:
    account-sid: ${TWILIO_ACCOUNT_SID}
    auth-token: ${TWILIO_AUTH_TOKEN}
    from-number: ${TWILIO_FROM_NUMBER}
  push:
    fcm-key: ${FCM_SERVER_KEY}
```

## Running Locally

```bash
# Build
mvn clean package

# Run
mvn spring-boot:run

# Or with Docker
docker-compose up -d notification-service
```

## Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `SERVER_PORT` | Server port | 8083 |
| `SPRING_REDIS_HOST` | Redis host | localhost |
| `SPRING_KAFKA_BOOTSTRAP_SERVERS` | Kafka brokers | localhost:9092 |
| `EMAIL_USERNAME` | SMTP username | - |
| `EMAIL_PASSWORD` | SMTP password | - |
| `TWILIO_ACCOUNT_SID` | Twilio Account SID | - |
| `TWILIO_AUTH_TOKEN` | Twilio Auth Token | - |
| `FCM_SERVER_KEY` | Firebase Cloud Messaging key | - |

## Database Schema

```sql
CREATE TABLE notification_log (
  id UUID PRIMARY KEY,
  recipient_id VARCHAR(255) NOT NULL,
  notification_type VARCHAR(50) NOT NULL,
  channel VARCHAR(20) NOT NULL,
  subject VARCHAR(255),
  message TEXT NOT NULL,
  status VARCHAR(20) NOT NULL,
  sent_at TIMESTAMP,
  delivered_at TIMESTAMP,
  failed_at TIMESTAMP
);
```

## Health Check

```bash
curl http://localhost:8083/actuator/health
```

## Logs

```bash
# View logs
docker-compose logs -f notification-service
```
