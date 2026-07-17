# Account Service

## Overview

The Account Service manages account lifecycle, balances, and ownership using Event Sourcing and CQRS patterns with a GraphQL API.

## Architecture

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

## Features

- **GraphQL API**: Flexible queries with subscriptions
- **Event Sourcing**: Complete audit trail
- **CQRS**: Separate read/write models
- **Real-time Updates**: WebSocket subscriptions
- **Pagination**: Cursor-based pagination

## Tech Stack

- Spring Boot 3.2
- Spring for GraphQL
- Axon Framework 4.8
- PostgreSQL (Read Model)

## GraphQL Schema

```graphql
type Account {
  id: ID!
  accountNumber: String!
  balance: BigDecimal!
  status: AccountStatus!
  transactions(first: Int, after: String): TransactionConnection!
}

type Query {
  getAccount(id: ID!): Account
  getAccountsByOwner(ownerId: String!): [Account!]!
}

type Mutation {
  createAccount(accountNumber: String!, ownerId: String!, initialBalance: BigDecimal!): Account!
  deposit(accountId: ID!, amount: BigDecimal!): Account!
  withdraw(accountId: ID!, amount: BigDecimal!): Account!
}

type Subscription {
  balanceUpdates(accountId: ID!): Account!
  transactionAlerts(ownerId: String!): Transaction!
}
```

## API Examples

### Query Account

```graphql
query {
  getAccount(id: "123e4567-e89b-12d3-a456-426614174000") {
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
```

### Create Account

```graphql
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
```

### Subscribe to Balance Updates

```graphql
subscription {
  balanceUpdates(accountId: "123e4567-e89b-12d3-a456-426614174000") {
    balance
    updatedAt
  }
}
```

## Running Locally

```bash
# Build
mvn clean package

# Run
mvn spring-boot:run

# Or with Docker
docker-compose up -d account-service
```

## Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `SERVER_PORT` | Server port | 8081 |
| `SPRING_DATASOURCE_URL` | PostgreSQL URL | jdbc:postgresql://localhost:5433/banking_query |
| `AXON_SERVER_URL` | Axon Server URL | http://localhost:8124 |
| `SPRING_KAFKA_BOOTSTRAP_SERVERS` | Kafka brokers | localhost:9092 |

## Event Types

| Event | Description |
|-------|-------------|
| `AccountCreatedEvent` | New account created |
| `MoneyDepositedEvent` | Deposit made |
| `MoneyWithdrawnEvent` | Withdrawal made |
| `AccountFrozenEvent` | Account frozen |
| `AccountClosedEvent` | Account closed |

## Database

### Read Model (PostgreSQL)

```sql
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

## Health Check

```bash
curl http://localhost:8081/actuator/health
```

## Logs

```bash
# View logs
docker-compose logs -f account-service
```
