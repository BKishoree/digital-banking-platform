# Fraud Detection Service

## Overview

The Fraud Detection Service provides real-time transaction analysis using rule-based engines, ML models, velocity checks, and geolocation analysis to detect fraudulent activities.

## Architecture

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

## Features

- **Real-time Analysis**: Sub-100ms fraud detection
- **Rule Engine**: Configurable fraud detection rules
- **ML Integration**: Spring AI for anomaly detection
- **Velocity Checks**: Track transaction frequency
- **Geolocation Analysis**: Location-based risk scoring
- **Risk Scoring**: Composite risk assessment (0-100)

## Tech Stack

- Spring Boot 3.2
- Spring AI (ML Integration)
- PostgreSQL
- Kafka

## Risk Levels

| Score Range | Risk Level | Action |
|-------------|------------|--------|
| 0-30 | LOW | Allow |
| 31-60 | MEDIUM | Allow + Log |
| 61-80 | HIGH | Flag for Review |
| 81-100 | CRITICAL | Block + Alert |

## Fraud Detection Rules

```yaml
fraud-rules:
  high-amount:
    threshold: 10000
    action: FLAG
    
  rapid-transactions:
    time-window: 300  # 5 minutes
    max-count: 5
    action: FLAG
    
  international-transaction:
    countries: [NK, IR, CU]
    action: BLOCK
    
  unusual-hours:
    start: 0  # midnight
    end: 5    # 5 AM
    action: FLAG
```

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/fraud/analyze` | Analyze transaction |
| GET | `/api/fraud/score/{transactionId}` | Get fraud score |
| GET | `/api/fraud/alerts` | Get fraud alerts |

## API Examples

### Analyze Transaction

```json
POST /api/fraud/analyze
{
  "transactionId": "tx-123",
  "accountId": "acc-456",
  "amount": 5000.00,
  "merchant": "Electronics Store",
  "location": {
    "latitude": 40.7128,
    "longitude": -74.0060,
    "country": "US",
    "city": "New York"
  },
  "timestamp": "2024-01-15T10:30:00Z"
}
```

### Response

```json
{
  "transactionId": "tx-123",
  "fraudScore": 45.5,
  "riskLevel": "MEDIUM",
  "flags": [
    "HIGH_AMOUNT",
    "NEW_MERCHANT"
  ],
  "action": "ALLOW",
  "analyzedAt": "2024-01-15T10:30:00Z"
}
```

## Running Locally

```bash
# Build
mvn clean package

# Run
mvn spring-boot:run

# Or with Docker
docker-compose up -d fraud-detection-service
```

## Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `SERVER_PORT` | Server port | 8084 |
| `SPRING_DATASOURCE_URL` | PostgreSQL URL | jdbc:postgresql://localhost:5433/banking_query |
| `SPRING_KAFKA_BOOTSTRAP_SERVERS` | Kafka brokers | localhost:9092 |

## Database Schema

```sql
CREATE TABLE fraud_analysis (
  id UUID PRIMARY KEY,
  transaction_id UUID NOT NULL,
  account_id UUID NOT NULL,
  fraud_score DECIMAL(5,2) NOT NULL,
  risk_level VARCHAR(20) NOT NULL,
  rule_results JSONB,
  analyzed_at TIMESTAMP NOT NULL,
  action_taken VARCHAR(50)
);
```

## Health Check

```bash
curl http://localhost:8084/actuator/health
```
