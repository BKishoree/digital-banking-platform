# Payment Service

## Overview

The Payment Service handles payment processing using the Saga Pattern for distributed transactions across multiple accounts.

## Architecture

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

## Features

- **Saga Pattern**: Distributed transaction management
- **Compensating Transactions**: Automatic rollbacks on failure
- **Event-Driven**: Asynchronous processing
- **Idempotency**: Safe retries
- **Payment Status Tracking**: Real-time status updates

## Tech Stack

- Spring Boot 3.2
- Axon Framework 4.8
- PostgreSQL
- Kafka

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/payments` | Create payment |
| GET | `/api/payments/{id}` | Get payment status |
| GET | `/api/payments` | List payments |
| POST | `/api/payments/{id}/cancel` | Cancel payment |

## API Examples

### Create Payment

```json
POST /api/payments
{
  "fromAccountId": "123e4567-e89b-12d3-a456-426614174000",
  "toAccountId": "987e6543-e21b-12d3-a456-426614174000",
  "amount": 500.00,
  "currency": "USD",
  "description": "Transfer to savings"
}
```

### Response

```json
{
  "id": "456e7890-e12b-34d5-a678-901234567890",
  "status": "PROCESSING",
  "fromAccountId": "123e4567-e89b-12d3-a456-426614174000",
  "toAccountId": "987e6543-e21b-12d3-a456-426614174000",
  "amount": 500.00,
  "createdAt": "2024-01-15T10:30:00Z"
}
```

## Saga Flow

```
┌─────────────────────────────────────────────────────────────┐
│                    Payment Saga                              │
│                                                             │
│  1. PaymentInitiated                                        │
│     └─▶ ValidateAccount(fromAccount)                       │
│                                                             │
│  2. AccountValidated                                        │
│     └─▶ DebitAccount(fromAccount, amount)                  │
│                                                             │
│  3. AccountDebited                                          │
│     └─▶ CreditAccount(toAccount, amount)                   │
│                                                             │
│  4. AccountCredited                                         │
│     └─▶ CompletePayment                                     │
│                                                             │
│  COMPENSATION (on failure):                                 │
│  - PaymentFailed → ReverseDebit                             │
│  - CompensationCompleted → CancelPayment                    │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

## Running Locally

```bash
# Build
mvn clean package

# Run
mvn spring-boot:run

# Or with Docker
docker-compose up -d payment-service
```

## Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `SERVER_PORT` | Server port | 8082 |
| `SPRING_DATASOURCE_URL` | PostgreSQL URL | jdbc:postgresql://localhost:5433/banking_query |
| `AXON_SERVER_URL` | Axon Server URL | http://localhost:8124 |
| `SPRING_KAFKA_BOOTSTRAP_SERVERS` | Kafka brokers | localhost:9092 |

## Payment States

```
INITIATED → PROCESSING → COMPLETED
                │
                └─▶ FAILED → COMPENSATING → CANCELLED
```

## Database Schema

```sql
CREATE TABLE payment_summary (
  id UUID PRIMARY KEY,
  from_account_id UUID NOT NULL,
  to_account_id UUID NOT NULL,
  amount DECIMAL(19,4) NOT NULL,
  status VARCHAR(20) NOT NULL,
  initiated_at TIMESTAMP NOT NULL,
  completed_at TIMESTAMP,
  failed_at TIMESTAMP,
  failure_reason TEXT
);
```

## Health Check

```bash
curl http://localhost:8082/actuator/health
```

## Logs

```bash
# View logs
docker-compose logs -f payment-service
```
