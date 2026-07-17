# API Documentation

## Overview

The Digital Banking Platform exposes multiple API types:
- **GraphQL**: Account Service (primary)
- **REST**: Payment Service, Notification Service, Fraud Detection Service
- **WebSocket**: Real-time notifications

---

## GraphQL API (Account Service)

### Endpoint

```
POST http://localhost:8080/graphql/account/graphql
```

### Schema

```graphql
type Account {
  id: ID!
  accountNumber: String!
  ownerId: String!
  balance: BigDecimal!
  currency: String!
  status: AccountStatus!
  createdAt: LocalDateTime!
  updatedAt: LocalDateTime!
  transactions(first: Int, after: String): TransactionConnection!
}

enum AccountStatus {
  ACTIVE
  INACTIVE
  FROZEN
  CLOSED
}

type Transaction {
  id: ID!
  type: TransactionType!
  amount: BigDecimal!
  description: String
  timestamp: LocalDateTime!
  balanceAfter: BigDecimal!
}

enum TransactionType {
  DEPOSIT
  WITHDRAWAL
  TRANSFER
}

type AccountConnection {
  edges: [AccountEdge!]!
  pageInfo: PageInfo!
  totalCount: Int!
}

type AccountEdge {
  node: Account!
  cursor: String!
}

type PageInfo {
  hasNextPage: Boolean!
  endCursor: String
}

type Query {
  getAccount(id: ID!): Account
  getAccountsByOwner(ownerId: String!): [Account!]!
  getAccounts(first: Int, after: String): AccountConnection!
  searchAccounts(query: String!, first: Int): AccountConnection!
}

type Mutation {
  createAccount(accountNumber: String!, ownerId: String!, initialBalance: BigDecimal!): Account!
  deposit(accountId: ID!, amount: BigDecimal!, description: String): Account!
  withdraw(accountId: ID!, amount: BigDecimal!): Account!
  transfer(fromAccountId: ID!, toAccountId: ID!, amount: BigDecimal!): TransferResult!
  freezeAccount(accountId: ID!): Account!
  unfreezeAccount(accountId: ID!): Account!
}

type Subscription {
  balanceUpdates(accountId: ID!): Account!
  transactionNotifications(ownerId: String!): Transaction!
  accountStatusChanges(accountId: ID!): AccountStatusChange!
}

type TransferResult {
  success: Boolean!
  fromAccount: Account
  toAccount: Account
  transactionId: ID
  errorMessage: String
}

scalar BigDecimal
scalar LocalDateTime
```

### Examples

#### Get Account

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
      pageInfo {
        hasNextPage
        endCursor
      }
    }
  }
}
```

#### Create Account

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
    status
  }
}
```

#### Deposit

```graphql
mutation {
  deposit(
    accountId: "123e4567-e89b-12d3-a456-426614174000"
    amount: 500.00
    description: "Paycheck"
  ) {
    id
    balance
  }
}
```

#### Subscribe to Balance Updates

```graphql
subscription {
  balanceUpdates(accountId: "123e4567-e89b-12d3-a456-426614174000") {
    id
    balance
    updatedAt
  }
}
```

---

## REST API (Payment Service)

### Base URL

```
http://localhost:8080/api/payments
```

### Endpoints

#### Create Payment

```
POST /api/payments
Content-Type: application/json

{
  "fromAccountId": "123e4567-e89b-12d3-a456-426614174000",
  "toAccountId": "987e6543-e21b-12d3-a456-426614174000",
  "amount": 500.00,
  "currency": "USD",
  "description": "Transfer to savings"
}
```

**Response (201 Created)**:

```json
{
  "id": "456e7890-e12b-34d5-a678-901234567890",
  "status": "PROCESSING",
  "fromAccountId": "123e4567-e89b-12d3-a456-426614174000",
  "toAccountId": "987e6543-e21b-12d3-a456-426614174000",
  "amount": 500.00,
  "currency": "USD",
  "createdAt": "2024-01-15T10:30:00Z"
}
```

#### Get Payment

```
GET /api/payments/{id}
```

**Response (200 OK)**:

```json
{
  "id": "456e7890-e12b-34d5-a678-901234567890",
  "status": "COMPLETED",
  "fromAccountId": "123e4567-e89b-12d3-a456-426614174000",
  "toAccountId": "987e6543-e21b-12d3-a456-426614174000",
  "amount": 500.00,
  "currency": "USD",
  "createdAt": "2024-01-15T10:30:00Z",
  "completedAt": "2024-01-15T10:30:05Z"
}
```

#### List Payments

```
GET /api/payments?userId=user-123&page=0&size=10
```

**Response (200 OK)**:

```json
{
  "content": [
    {
      "id": "456e7890-e12b-34d5-a678-901234567890",
      "status": "COMPLETED",
      "amount": 500.00,
      "createdAt": "2024-01-15T10:30:00Z"
    }
  ],
  "totalElements": 25,
  "totalPages": 3,
  "currentPage": 0
}
```

#### Cancel Payment

```
POST /api/payments/{id}/cancel
```

**Response (200 OK)**:

```json
{
  "id": "456e7890-e12b-34d5-a678-901234567890",
  "status": "CANCELLED"
}
```

---

## WebSocket API (Notification Service)

### Connection

```javascript
// JavaScript
const socket = new SockJS('http://localhost:8080/ws/notifications');
const stompClient = Stomp.over(socket);

stompClient.connect({
  Authorization: 'Bearer <jwt-token>'
}, (frame) => {
  console.log('Connected:', frame);
  
  // Subscribe to user queue
  stompClient.subscribe('/user/queue/notifications', (message) => {
    const notification = JSON.parse(message.body);
    console.log('Notification:', notification);
  });
  
  // Subscribe to transaction updates
  stompClient.subscribe('/topic/transactions', (update) => {
    console.log('Transaction update:', update);
  });
});
```

### Message Format

```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "type": "PAYMENT_SUCCESS",
  "title": "Payment Completed",
  "message": "Your payment of $500.00 has been processed",
  "timestamp": "2024-01-15T10:30:00Z",
  "metadata": {
    "paymentId": "456e7890-e12b-34d5-a678-901234567890",
    "amount": "500.00"
  }
}
```

---

## Fraud Detection API

### Base URL

```
http://localhost:8080/api/fraud
```

### Analyze Transaction

```
POST /api/fraud/analyze
Content-Type: application/json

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
  }
}
```

**Response (200 OK)**:

```json
{
  "transactionId": "tx-123",
  "fraudScore": 45.5,
  "riskLevel": "MEDIUM",
  "flags": ["HIGH_AMOUNT", "NEW_MERCHANT"],
  "action": "ALLOW",
  "analyzedAt": "2024-01-15T10:30:00Z"
}
```

---

## Audit API

### Base URL

```
http://localhost:8080/api/audit
```

### Get Audit Trail

```
GET /api/audit/trail/ACCOUNT/123e4567-e89b-12d3-a456-426614174000
```

**Response (200 OK)**:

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
        "ownerId": "user-123"
      }
    }
  ]
}
```

---

## Authentication

All API requests require a JWT token in the Authorization header:

```
Authorization: Bearer <jwt-token>
```

### Getting a Token

```
POST /api/auth/login
Content-Type: application/json

{
  "username": "user@example.com",
  "password": "password"
}
```

**Response**:

```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIs...",
  "tokenType": "Bearer",
  "expiresIn": 3600
}
```

---

## Rate Limits

| Endpoint | Limit | Window |
|----------|-------|--------|
| GraphQL | 100 requests | 1 minute |
| REST | 100 requests | 1 minute |
| WebSocket | 1 connection | per user |
| Auth | 10 requests | 1 minute |

---

## Error Responses

### 400 Bad Request

```json
{
  "error": "VALIDATION_ERROR",
  "message": "Invalid request parameters",
  "details": [
    {
      "field": "amount",
      "message": "Amount must be positive"
    }
  ]
}
```

### 401 Unauthorized

```json
{
  "error": "UNAUTHORIZED",
  "message": "Invalid or missing authentication token"
}
```

### 404 Not Found

```json
{
  "error": "NOT_FOUND",
  "message": "Resource not found"
}
```

### 500 Internal Server Error

```json
{
  "error": "INTERNAL_ERROR",
  "message": "An unexpected error occurred"
}
```
