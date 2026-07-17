# Audit Service

## Overview

The Audit Service provides a complete audit trail using Event Sourcing, capturing every action in the system for compliance and regulatory requirements.

## Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                    AUDIT SERVICE                            │
│                                                             │
│  ┌─────────────────────────────────────────────────────┐   │
│  │              Audit Aggregate (Axon)                  │   │
│  │  ┌──────────┐  ┌──────────┐  ┌──────────┐         │   │
│  │  │  Audit   │  │  Event   │  │  State   │         │   │
│  │  │Aggregate │  │  Store   │  │ Rebuild  │         │   │
│  │  └──────────┘  └──────────┘  └──────────┘         │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                             │
│  ┌─────────────────────────────────────────────────────┐   │
│  │              Event Handlers                         │   │
│  │  ┌──────────┐  ┌──────────┐  ┌──────────┐         │   │
│  │  │ Account  │  │ Payment  │  │  Fraud   │         │   │
│  │  │ Events   │  │ Events   │  │  Events  │         │   │
│  │  └──────────┘  └──────────┘  └──────────┘         │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                             │
│  ┌─────────────────────────────────────────────────────┐   │
│  │              Query Handlers                         │   │
│  │  ┌──────────┐  ┌──────────┐  ┌──────────┐         │   │
│  │  │  Audit   │  │  Report  │  │Compliance│         │   │
│  │  │  Trail   │  │Generator │  │  Check   │         │   │
│  │  └──────────┘  └──────────┘  └──────────┘         │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

## Features

- **Complete Audit Trail**: Every action recorded
- **Event Sourcing**: Immutable audit history
- **Compliance Reports**: Generate regulatory reports
- **Real-time Monitoring**: Live audit event streaming
- **Search & Filter**: Full-text search across audit logs

## Tech Stack

- Spring Boot 3.2
- Axon Framework 4.8
- PostgreSQL (Event Store)
- Kafka

## Audit Event Types

| Event Type | Description |
|------------|-------------|
| `AccountCreatedEvent` | New account created |
| `MoneyDepositedEvent` | Deposit made |
| `MoneyWithdrawnEvent` | Withdrawal made |
| `PaymentInitiatedEvent` | Payment started |
| `PaymentCompletedEvent` | Payment finished |
| `FraudDetectedEvent` | Fraud detected |
| `AccountFrozenEvent` | Account frozen |
| `UserLoginEvent` | User login attempt |

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/audit/trail/{entityType}/{entityId}` | Get audit trail |
| GET | `/api/audit/events` | List all events |
| GET | `/api/audit/reports/compliance` | Generate compliance report |
| GET | `/api/audit/reports/transactions` | Transaction report |

## API Examples

### Get Audit Trail

```json
GET /api/audit/trail/ACCOUNT/123e4567-e89b-12d3-a456-426614174000
```

### Response

```json
{
  "entityType": "ACCOUNT",
  "entityId": "123e4567-e89b-12d3-a456-426614174000",
  "events": [
    {
      "eventId": "evt-001",
      "eventType": "AccountCreatedEvent",
      "timestamp": "2024-01-15T10:00:00Z",
      "details": {
        "accountNumber": "ACC-001",
        "ownerId": "user-123",
        "initialBalance": 1000.00
      }
    },
    {
      "eventId": "evt-002",
      "eventType": "MoneyDepositedEvent",
      "timestamp": "2024-01-15T10:30:00Z",
      "details": {
        "amount": 500.00,
        "description": "Paycheck"
      }
    }
  ]
}
```

### Generate Compliance Report

```json
GET /api/audit/reports/compliance?startDate=2024-01-01&endDate=2024-01-31
```

### Response

```json
{
  "reportType": "COMPLIANCE",
  "period": {
    "start": "2024-01-01",
    "end": "2024-01-31"
  },
  "summary": {
    "totalTransactions": 15420,
    "totalAmount": 5234567.89,
    "fraudAlerts": 23,
    "blockedTransactions": 5
  }
}
```

## Event Store Schema

```sql
-- Immutable event store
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

## Running Locally

```bash
# Build
mvn clean package

# Run
mvn spring-boot:run

# Or with Docker
docker-compose up -d audit-service
```

## Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `SERVER_PORT` | Server port | 8085 |
| `SPRING_DATASOURCE_URL` | PostgreSQL URL | jdbc:postgresql://localhost:5432/eventstore |
| `AXON_SERVER_URL` | Axon Server URL | http://localhost:8124 |
| `SPRING_KAFKA_BOOTSTRAP_SERVERS` | Kafka brokers | localhost:9092 |

## Health Check

```bash
curl http://localhost:8085/actuator/health
```

## Logs

```bash
# View logs
docker-compose logs -f audit-service
```
