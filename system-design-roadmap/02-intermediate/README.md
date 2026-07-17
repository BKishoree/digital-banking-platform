# Intermediate Level - Design Patterns & Core Concepts

## Overview

Learn design patterns, API design, caching, messaging, and security.

---

## 1. Design Patterns

### 1.1 Creational Patterns

| Pattern | Purpose | Example |
|---------|---------|---------|
| **Singleton** | Single instance | Database connection pool |
| **Factory** | Create objects without specifying class | Payment processor factory |
| **Builder** | Construct complex objects step by step | Account builder |
| **Prototype** | Clone existing objects | Template copying |

```java
// Builder Pattern
Account account = Account.builder()
        .id(UUID.randomUUID())
        .accountNumber("ACC-001")
        .balance(BigDecimal.valueOf(1000))
        .status(AccountStatus.ACTIVE)
        .build();

// Factory Pattern
PaymentProcessor processor = PaymentProcessorFactory.create("CREDIT_CARD");
processor.processPayment(amount);
```

### 1.2 Structural Patterns

| Pattern | Purpose | Example |
|---------|---------|---------|
| **Adapter** | Convert interface | Legacy system integration |
| **Decorator** | Add behavior dynamically | Logging wrapper |
| **Facade** | Simplify complex subsystem | Payment service facade |
| **Proxy** | Control access | Caching proxy |

### 1.3 Behavioral Patterns

| Pattern | Purpose | Example |
|---------|---------|---------|
| **Observer** | Notify dependents | Event listeners |
| **Strategy** | Swap algorithms | Different payment methods |
| **Command** | Encapsulate requests | Undo/Redo operations |
| **Chain of Responsibility** | Pass request along | Middleware chain |

```java
// Strategy Pattern
public interface FraudDetectionStrategy {
    FraudScore analyze(Transaction transaction);
}

public class RuleBasedStrategy implements FraudDetectionStrategy { ... }
public class MLBasedStrategy implements FraudDetectionStrategy { ... }

// Use different strategies
FraudDetectionStrategy strategy = useML ? new MLBasedStrategy() : new RuleBasedStrategy();
```

---

## 2. API Design

### 2.1 REST Best Practices

```
Good:
GET    /api/accounts          → List accounts
GET    /api/accounts/123      → Get account
POST   /api/accounts          → Create account
PUT    /api/accounts/123      → Update account
DELETE /api/accounts/123      → Delete account

Bad:
GET    /api/getAccounts
POST   /api/createAccount
POST   /api/account/delete/123
```

### 2.2 API Versioning

```
/api/v1/accounts
/api/v2/accounts

or

/api/accounts?version=1
```

### 2.3 Pagination

```json
{
  "data": [...],
  "pagination": {
    "page": 1,
    "size": 10,
    "total": 100,
    "totalPages": 10
  }
}
```

### 2.4 Error Response

```json
{
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "Invalid request",
    "details": [
      {
        "field": "email",
        "message": "Email is required"
      }
    ]
  }
}
```

---

## 3. Caching

### 3.1 Caching Strategies

| Strategy | Description | Use Case |
|----------|-------------|----------|
| **Cache-Aside** | App manages cache | Most common |
| **Read-Through** | Cache reads from DB | Read-heavy |
| **Write-Through** | Cache writes to DB | Data consistency |
| **Write-Behind** | Async write to DB | High write throughput |

### 3.2 Redis Basics

```java
// String
redis.set("user:123", userJson);
String user = redis.get("user:123");

// Hash
redis.hset("user:123", "name", "John");
redis.hset("user:123", "email", "john@example.com");
Map<String, String> user = redis.hgetAll("user:123");

// List
redis.lpush("queue", task1, task2);
String task = redis.rpop("queue");

// Set
redis.sadd("online-users", userId);
boolean isOnline = redis.sismember("online-users", userId);

// Sorted Set (Leaderboard)
redis.zadd("leaderboard", score, userId);
Set<String> top10 = redis.zrevrange("leaderboard", 0, 9);
```

### 3.3 Cache Invalidation

```
When to invalidate:
1. Data updated → Invalidate cache
2. TTL expired → Auto-invalidate
3. Memory full → LRU eviction

Strategies:
- Time-based (TTL)
- Event-based (on write)
- Manual (admin action)
```

---

## 4. Message Queues

### 4.1 Synchronous vs Asynchronous

```
Synchronous (REST):
Client → Service A → Service B → Service A → Client
Problem: Client waits for all services

Asynchronous (Queue):
Client → Service A → Queue → Service B
Client ← Service A (immediately)
Benefit: Client doesn't wait
```

### 4.2 Kafka vs RabbitMQ

| Feature | Kafka | RabbitMQ |
|---------|-------|----------|
| Model | Pub/Sub | Message Queue |
| Throughput | Very High | High |
| Ordering | Per partition | Per queue |
| Retention | Configurable | Until consumed |
| Use Case | Event streaming | Task queues |

### 4.3 Pub/Sub Pattern

```
┌─────────────┐         ┌─────────────┐
│  Publisher  │ ──────▶ │    Topic    │
└─────────────┘         └──────┬──────┘
                               │
              ┌────────────────┼────────────────┐
              ▼                ▼                ▼
        ┌──────────┐    ┌──────────┐    ┌──────────┐
        │Consumer 1│    │Consumer 2│    │Consumer 3│
        └──────────┘    └──────────┘    └──────────┘
```

---

## 5. Authentication & Security

### 5.1 JWT Structure

```
Header.Payload.Signature

Header: {"alg": "HS256", "typ": "JWT"}
Payload: {"sub": "user-123", "exp": 1704067200}
Signature: HMACSHA256(base64(header) + "." + base64(payload), secret)
```

### 5.2 OAuth2 Flows

```
Authorization Code Flow (Web Apps):
1. User → Auth Server → Login
2. Auth Server → Client → Authorization Code
3. Client → Auth Server → Exchange Code for Token
4. Auth Server → Client → Access Token

Client Credentials Flow (Service-to-Service):
1. Client → Auth Server → Client ID + Secret
2. Auth Server → Client → Access Token
```

### 5.3 Security Checklist

- [ ] HTTPS everywhere
- [ ] JWT with short expiry
- [ ] Refresh tokens
- [ ] Rate limiting
- [ ] Input validation
- [ ] SQL injection prevention
- [ ] XSS prevention
- [ ] CORS configured

---

## 6. Database Design

### 6.1 Normalization

| Normal Form | Rule |
|-------------|------|
| 1NF | Atomic values, no repeating groups |
| 2NF | 1NF + No partial dependencies |
| 3NF | 2NF + No transitive dependencies |

### 6.2 Indexing

```sql
-- Single column index
CREATE INDEX idx_users_email ON users(email);

-- Composite index
CREATE INDEX idx_orders_user_date ON orders(user_id, created_at);

-- Partial index
CREATE INDEX idx_active_users ON users(email) WHERE status = 'ACTIVE';
```

### 6.3 Query Optimization

```sql
-- Bad: Select all
SELECT * FROM orders;

-- Good: Select specific columns
SELECT id, total, status FROM orders;

-- Bad: No index usage
SELECT * FROM orders WHERE user_id = 123;

-- Good: Add index
CREATE INDEX idx_orders_user_id ON orders(user_id);
```

---

## Intermediate Projects

| Project | Skills Learned |
|---------|----------------|
| E-commerce API | REST, Auth, Database Design |
| Real-time Chat | WebSockets, Message Queue |
| URL Shortener | Caching, Hashing |
| Task Scheduler | Queues, Background Jobs |

---

## Checklist

- [ ] Design patterns understood
- [ ] Can design REST APIs
- [ ] Redis caching implemented
- [ ] Message queue basics
- [ ] JWT authentication working
- [ ] Database optimization done
