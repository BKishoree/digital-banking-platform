# Microservices Concepts - Deep Dive

## Table of Contents

1. [Event Sourcing](#event-sourcing)
2. [CQRS](#cqrs)
3. [Saga Pattern](#saga-pattern)
4. [Circuit Breaker](#circuit-breaker)
5. [API Gateway](#api-gateway)
6. [Service Discovery](#service-discovery)
7. [Distributed Tracing](#distributed-tracing)
8. [Event Streaming (Kafka)](#event-streaming)
9. [Domain-Driven Design](#domain-driven-design)
10. [Microservices Patterns](#microservices-patterns)

---

## Event Sourcing

### What Is It?

Event Sourcing is a pattern where you store every change to application state as an immutable event. Instead of storing just the current state, you store the complete history of all changes.

### Traditional vs Event Sourcing

```
TRADITIONAL APPROACH:
┌─────────────────────────────────────────┐
│           Account Table                 │
├─────────────────────────────────────────┤
│ ID: 12345                              │
│ Balance: $5,000                        │
│ Status: ACTIVE                         │
│ Updated: 2024-01-15                    │
└─────────────────────────────────────────┘

Problem: What was the balance on January 10th? Unknown.


EVENT SOURCING APPROACH:
┌─────────────────────────────────────────┐
│           Event Store                   │
├─────────────────────────────────────────┤
│ Event 1: AccountCreated    - $0        │
│ Event 2: MoneyDeposited    - $1,000    │
│ Event 3: MoneyDeposited    - $2,000    │
│ Event 4: MoneyWithdrawn    - $500      │
│ Event 5: MoneyDeposited    - $2,500    │
│ Current Balance: $5,000 (calculated)   │
└─────────────────────────────────────────┘

Answer: Replay events up to January 10th.
```

### Real-World Analogy

Think of your bank account:

- You don't just know your current balance
- You have a statement showing every transaction
- You can see what happened on any specific day
- The bank never deletes transaction history

### Implementation

```java
// EVENT - Immutable fact that happened
public record AccountCreatedEvent(
    UUID accountId,
    String accountNumber,
    String ownerId,
    BigDecimal initialBalance,
    LocalDateTime occurredAt
) {}

public record MoneyDepositedEvent(
    UUID accountId,
    BigDecimal amount,
    String description,
    BigDecimal newBalance,
    LocalDateTime occurredAt
) {}

// AGGREGATE - Business entity that generates events
@Aggregate
public class AccountAggregate {

    @AggregateIdentifier
    private UUID accountId;
    private BigDecimal balance;
    private AccountStatus status;

    @CommandHandler
    public AccountAggregate(CreateAccountCommand command) {
        // Apply event (don't save directly)
        AggregateLifecycle.apply(new AccountCreatedEvent(
            UUID.randomUUID(),
            command.getAccountNumber(),
            command.getOwnerId(),
            command.getInitialBalance(),
            LocalDateTime.now()
        ));
    }

    @EventSourcingHandler
    public void on(AccountCreatedEvent event) {
        // Rebuild state from event
        this.accountId = event.accountId();
        this.balance = event.initialBalance();
        this.status = AccountStatus.ACTIVE;
    }
}
```

### Benefits

| Benefit | Description |
|---------|-------------|
| Complete Audit Trail | Every change is recorded permanently |
| Time Travel | Query state at any point in history |
| Debugging | Replay events to reproduce bugs |
| Analytics | Run different analyses on same events |
| Undo/Redo | Revert to any previous state |

### Drawbacks

| Drawback | Mitigation |
|----------|------------|
| Increased complexity | Use Axon Framework |
| Event versioning | Event upcasting |
| Query complexity | Use CQRS with read models |
| Storage growth | Snapshots, event archiving |

---

## CQRS (Command Query Responsibility Segregation)

### What Is It?

CQRS separates the read model (queries) from the write model (commands). Instead of one model doing everything, you have specialized models.

### The Problem

```
SAME MODEL FOR READS AND WRITES:

class Account {
    void withdraw(BigDecimal amount) { ... }  // Complex business rules
    BigDecimal getBalance() { ... }            // Simple query
    List<Transaction> getHistory() { ... }     // Complex aggregation
}

Problems:
- Write operations need validation, business rules
- Read operations need speed, aggregations, reports
- They have different performance requirements
```

### The Solution

```
┌─────────────────────────────────────────────────────────────┐
│                         CQRS                                │
│                                                             │
│   COMMAND SIDE                    QUERY SIDE                │
│   (Write Model)                   (Read Model)              │
│                                                             │
│   ┌─────────────────┐            ┌─────────────────┐       │
│   │ CreateAccount   │            │ AccountSummary  │       │
│   │ DepositMoney    │    Events  │ TransactionList │       │
│   │ WithdrawMoney   │ ────────▶  │ BalanceReport   │       │
│   │                 │            │                 │       │
│   └────────┬────────┘            └────────┬────────┘       │
│            │                              │                 │
│            ▼                              ▼                 │
│   ┌─────────────────┐            ┌─────────────────┐       │
│   │  Event Store    │            │  PostgreSQL     │       │
│   │  (Append-only)  │            │  (Optimized     │       │
│   │                 │            │   for reads)    │       │
│   └─────────────────┘            └─────────────────┘       │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

### Write Side

```java
// Command Handler - Enforces business rules
@Component
public class AccountCommandHandler {

    @CommandHandler
    public UUID handle(CreateAccountCommand command) {
        // Business rule validation
        if (command.getInitialBalance().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalStateException("Initial balance cannot be negative");
        }

        // Generate event
        AccountCreatedEvent event = new AccountCreatedEvent(
            UUID.randomUUID(),
            command.getAccountNumber(),
            command.getOwnerId(),
            command.getInitialBalance(),
            LocalDateTime.now()
        );

        // Store event (append-only)
        eventStore.append(event);
        
        return event.accountId();
    }
}
```

### Read Side

```java
// Projector - Updates read model from events
@Component
public class AccountProjector {

    @EventHandler
    public void on(AccountCreatedEvent event) {
        // Insert into optimized read database
        jdbcTemplate.update(
            "INSERT INTO account_summary (id, owner, balance, status) VALUES (?, ?, ?, ?)",
            event.accountId(),
            event.ownerId(),
            event.initialBalance(),
            "ACTIVE"
        );
    }

    @EventHandler
    public void on(MoneyDepositedEvent event) {
        // Update read model
        jdbcTemplate.update(
            "UPDATE account_summary SET balance = ? WHERE id = ?",
            event.newBalance(),
            event.accountId()
        );
    }
}

// Query Handler - Fast reads
@Component
public class AccountQueryHandler {

    @QueryHandler
    public AccountSummary handle(GetAccountQuery query) {
        // Direct read from optimized database
        return jdbcTemplate.queryForObject(
            "SELECT * FROM account_summary WHERE id = ?",
            accountMapper,
            query.getAccountId()
        );
    }
}
```

### Real-World Analogy

Think of a restaurant:

- **Kitchen (Write Side)**: Prepares food, follows recipes, handles complex operations
- **Waiter (Read Side)**: Takes orders, delivers food, simple interactions
- **Order Ticket (Event)**: Connects kitchen and waiter

The kitchen doesn't need to know about the waiter, and vice versa.

---

## Saga Pattern

### What Is It?

Saga Pattern manages distributed transactions across multiple microservices. If one step fails, it executes compensating transactions (rollbacks) in reverse order.

### The Problem

```
TRANSFER MONEY BETWEEN ACCOUNTS:

Account Service A (Database A)
Account Service B (Database B)

Traditional approach:
BEGIN TRANSACTION;
  UPDATE accounts SET balance = balance - 100 WHERE id = 'A';
  UPDATE accounts SET balance = balance + 100 WHERE id = 'B';
COMMIT;

Problem: You can't use a single transaction across two databases!
```

### Without Saga

```
Step 1: Debit Account A    ✓ Success
Step 2: Credit Account B   ✗ Network failure!

Result: Money disappeared from A but never arrived at B
```

### With Saga

```
Forward Transaction:
  1. Debit Account A      ✓
  2. Credit Account B     ✗ FAIL

Compensating Transaction (in reverse):
  2. Reverse credit to B  (skipped - never happened)
  1. Reverse debit to A   ✓
  
Result: Account A gets its money back
```

### Two Flavors

**Choreography (Event-driven, decentralized):**

```
Account Service:
  Receives "TransferMoney" command
  Emits "MoneyDebited" event
  
Payment Service:
  Listens for "MoneyDebited"
  Credits destination account
  Emits "MoneyCredited" event
  
Notification Service:
  Listens for "MoneyCredited"
  Sends notification
```

**Orchestration (Central coordinator):**

```
Payment Saga Orchestrator:
  Step 1: Send "DebitAccount" to Account Service
  Wait for "AccountDebited"
  
  Step 2: Send "CreditAccount" to Account Service
  Wait for "AccountCredited"
  
  Step 3: Send "CompletePayment" to Payment Service
  
  If any step fails → Execute compensating actions
```

### Implementation

```java
@Saga
public class PaymentSaga {

    @Autowired
    private transient CommandGateway commandGateway;

    private UUID paymentId;
    private UUID fromAccountId;
    private UUID toAccountId;
    private BigDecimal amount;

    @StartSaga
    @EventHandler
    public void on(PaymentInitiatedEvent event) {
        this.paymentId = event.paymentId();
        this.fromAccountId = event.fromAccountId();
        this.toAccountId = event.toAccountId();
        this.amount = event.amount();

        // Step 1: Validate accounts
        commandGateway.send(new ValidateAccountCommand(
            UUID.randomUUID(),
            fromAccountId,
            "DEBIT_VALIDATION"
        ));
    }

    @EventHandler
    public void on(AccountValidatedEvent event) {
        // Step 2: Debit from source
        commandGateway.send(new DebitAccountCommand(
            UUID.randomUUID(),
            fromAccountId,
            amount,
            paymentId
        ));
    }

    @EventHandler
    public void on(AccountDebitedEvent event) {
        // Step 3: Credit to destination
        commandGateway.send(new CreditAccountCommand(
            UUID.randomUUID(),
            toAccountId,
            amount,
            paymentId
        ));
    }

    @EventHandler
    public void on(AccountCreditedEvent event) {
        // Step 4: Complete payment
        commandGateway.send(new CompletePaymentCommand(
            UUID.randomUUID(),
            paymentId
        ));
    }

    // COMPENSATING ACTIONS
    @EventHandler
    public void on(PaymentFailedEvent event) {
        // Something failed - reverse the debit
        commandGateway.send(new ReverseDebitCommand(
            UUID.randomUUID(),
            fromAccountId,
            amount,
            paymentId
        ));
    }
}
```

### Real-World Analogy

Think of booking a vacation:

1. Book flight ✓
2. Book hotel ✓
3. Book rental car ✗ (not available)

Compensating actions (in reverse):
3. Cancel rental car booking (skipped)
2. Cancel hotel booking ✓
1. Cancel flight ✓

Result: You're back to where you started, no money lost.

---

## Circuit Breaker

### What Is It?

Circuit Breaker prevents cascading failures by stopping calls to a failing service. It's like an electrical circuit breaker that trips when there's too much current.

### The Cascading Failure Problem

```
Without Circuit Breaker:

User Service (healthy)
  └─ calls Payment Service (healthy)
       └─ calls Account Service (DOWN!)

What happens:
  1. Payment Service waits for Account Service
  2. Threads pile up waiting
  3. Payment Service runs out of threads
  4. Payment Service becomes unresponsive
  5. User Service calls Payment Service
  6. User Service becomes unresponsive
  7. Everything collapses
```

### The Circuit Breaker Solution

```
State Machine:

CLOSED (Normal)
  │
  │ Failure count exceeds threshold
  ▼
OPEN (Circuit Tripped)
  │
  │ Timeout expires
  ▼
HALF-OPEN (Testing)
  │
  ├─ Success → CLOSED
  └─ Failure → OPEN
```

### Implementation

```java
@Configuration
public class CircuitBreakerConfig {

    @Bean
    public CircuitBreakerRegistry circuitBreakerRegistry() {
        CircuitBreakerConfig config = CircuitBreakerConfig.custom()
            .failureRateThreshold(50)           // Open at 50% failure
            .waitDurationInOpenState(Duration.ofSeconds(30))
            .slidingWindowSize(10)              // Check last 10 calls
            .minimumNumberOfCalls(5)            // Need at least 5 calls
            .permittedNumberOfCallsInHalfOpenState(3)
            .recordExceptions(ExternalServiceException.class)
            .ignoreExceptions(BusinessException.class)
            .build();

        return CircuitBreakerRegistry.of(config);
    }
}

@Service
public class PaymentService {

    private final CircuitBreaker circuitBreaker;
    private final AccountServiceClient accountClient;

    @CircuitBreaker(name = "accountService", fallbackMethod = "fallbackDebit")
    public Mono<Account> debitAccount(UUID accountId, BigDecimal amount) {
        return accountClient.debit(accountId, amount);
    }

    // Fallback - what happens when circuit is open
    private Mono<Account> fallbackDebit(UUID accountId, BigDecimal amount, Throwable t) {
        log.error("Account service unavailable, using fallback", t);
        
        // Queue for later processing
        pendingTransactionsQueue.add(new PendingDebit(accountId, amount));
        
        return Mono.just(Account.builder()
            .id(accountId)
            .status("PENDING")
            .message("Transaction queued - service temporarily unavailable")
            .build());
    }
}
```

### Real-World Analogy

Think of a power grid:

- **CLOSED**: Power flows normally
- **OPEN**: Circuit breaker trips, power stops
- **HALF-OPEN**: Power company tests if the issue is fixed

Without it, a fault in one area could damage equipment across the entire grid.

---

## API Gateway

### What Is It?

API Gateway is a single entry point for all client requests. It handles cross-cutting concerns like authentication, rate limiting, and routing.

### The Problem

```
Without API Gateway:

Client ──▶ Account Service (port 8081)
Client ──▶ Payment Service (port 8082)
Client ──▶ Notification Service (port 8083)

Problems:
- Client needs to know all service URLs
- Authentication duplicated in every service
- Rate limiting duplicated in every service
- SSL termination duplicated in every service
```

### The Solution

```
┌─────────────────────────────────────────────────────────────┐
│                    API GATEWAY                              │
│                                                             │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐  │
│  │  Rate    │  │   JWT    │  │  Route   │  │  SSL     │  │
│  │ Limiting │  │  Auth    │  │  Config  │  │ Terminate│  │
│  └──────────┘  └──────────┘  └──────────┘  └──────────┘  │
│                                                             │
└─────────────────────────────────────────┬───────────────────┘
                                          │
        ┌─────────────┬─────────────┬─────┘
        │             │             │
   Account Service  Payment  Notification Service
```

### Implementation

```java
@Configuration
public class GatewayConfig {

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
            .route("account-graphql", r -> r
                .path("/graphql/account/**")
                .filters(f -> f
                    .addRequestHeader("X-Source", "gateway")
                    .requestRateLimiter(config -> config
                        .setRedisRateLimiter(redisRateLimiter())
                        .setKeyResolver(userKeyResolver()))
                    .circuitBreaker(config -> config
                        .setName("accountService")
                        .setFallbackUri("forward:/fallback/account")))
                .uri("lb://account-service"))
            .route("payment-api", r -> r
                .path("/api/payments/**")
                .filters(f -> f
                    .retry(config -> config.setRetries(3))
                    .circuitBreaker(config -> config
                        .setName("paymentService")
                        .setFallbackUri("forward:/fallback/payment")))
                .uri("lb://payment-service"))
            .build();
    }

    @Bean
    public RedisRateLimiter redisRateLimiter() {
        return new RedisRateLimiter(10, 20, 1);
    }
}
```

### Real-World Analogy

Think of a hotel reception:

- Guests (clients) don't call rooms directly
- They call reception (gateway)
- Reception authenticates guests
- Reception routes calls to correct rooms
- Reception handles complaints (fallbacks)

---

## Distributed Tracing

### What Is It?

Distributed Tracing tracks a request as it flows through multiple services. It helps you understand where time is spent and where failures occur.

### The Problem

```
Request goes through 5 services. Something fails. Where?

Without tracing:
  Gateway logs: "Request received"
  Account logs: "Validating account"
  Payment logs: "Processing payment"
  Notification logs: "Sending notification"
  
  Which service failed? Which request? Correlation is manual.
```

### The Solution

```
Every request gets a TRACE ID. Every operation gets a SPAN ID.

Trace ID: abc-123-def-456

Gateway (Span 1, 2ms)
  │
  ├─ Account Service (Span 2, 15ms)
  │     │
  │     └─ Database Query (Span 3, 8ms)
  │
  └─ Payment Service (Span 4, 45ms)
        │
        ├─ Kafka Publish (Span 5, 3ms)
        │
        └─ Notification Service (Span 6, 20ms)
              │
              └─ Email Send (Span 7, 2000ms)
```

### Implementation

```yaml
# application.yml
management:
  tracing:
    sampling:
      probability: 1.0
  zipkin:
    tracing:
      endpoint: http://zipkin:9411/api/v2/spans
```

```java
@Service
public class FraudDetectionService {

    private final Tracer tracer;

    public FraudScore analyzeTransaction(TransactionDto transaction) {
        Span span = tracer.nextSpan().name("fraud-analysis");
        try (Tracer.SpanInScope ws = tracer.withSpan(span.start())) {
            
            span.tag("transaction.id", transaction.getId().toString());
            span.tag("transaction.amount", transaction.getAmount().toString());
            
            FraudScore score = performAnalysis(transaction);
            
            span.tag("fraud.score", String.valueOf(score.getScore()));
            span.tag("fraud.riskLevel", score.getRiskLevel().toString());
            
            return score;
        } catch (Exception e) {
            span.tag("error", e.getMessage());
            span.error(e);
            throw e;
        } finally {
            span.end();
        }
    }
}
```

### Real-World Analogy

Think of a package delivery:

- Each package has a tracking number (Trace ID)
- Each stop gets scanned (Span)
- You can see: Warehouse → Truck → Hub → Truck → Destination
- If delayed, you know exactly where

---

## Event Streaming (Kafka)

### What Is It?

Event Streaming is a pattern where services communicate by producing and consuming events through a message broker like Apache Kafka.

### The Problem

```
REST (Synchronous):
  Account Service ──HTTP──▶ Payment Service ──HTTP──▶ Notification Service
  
  Problems:
  1. Payment Service must be up when Account Service calls
  2. Account Service waits for Payment Service
  3. If Notification Service is slow, everything slows down
  4. Tight coupling - services know about each other
```

### The Solution

```
Kafka (Asynchronous):
  Account Service ──Publish──▶ Kafka Topic ──Subscribe──▶ Payment Service
                                                ──Subscribe──▶ Notification Service
                                                ──Subscribe──▶ Audit Service
  
  Benefits:
  1. Services don't know about each other
  2. Account Service publishes and moves on
  3. Each service consumes at its own pace
  4. If Notification Service is down, messages wait
```

### Core Concepts

```java
// PRODUCER
@Component
public class AccountEventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publishAccountCreated(AccountCreatedEvent event) {
        kafkaTemplate.send(
            "account-events",           // Topic
            event.accountId().toString(), // Key
            event                        // Value
        );
    }
}

// CONSUMER
@Component
public class NotificationEventHandler {

    @KafkaListener(
        topics = "account-events",
        groupId = "notification-service"
    )
    public void handleAccountCreated(AccountCreatedEvent event) {
        notificationService.sendWelcomeEmail(event.ownerId());
    }
}
```

### Real-World Analogy

Think of a newspaper:

- Publisher (Producer) prints newspaper
- Newspaper (Topic) sits on stand
- Subscribers (Consumers) pick up copies
- Each subscriber reads at their own pace
- Publisher doesn't know who reads

---

## Domain-Driven Design (DDD)

### What Is It?

DDD is an approach to software development that focuses on modeling software to match a domain according to input from experts.

### Core Concepts

```
Domain: The business area (Banking)

Bounded Context: Explicit boundaries within the domain
├── Account Context
├── Payment Context
├── Notification Context
└── Fraud Detection Context

Aggregate: A cluster of objects treated as a unit
├── Account Aggregate
│   ├── Account (root)
│   ├── Transaction
│   └── Balance

Value Object: An object defined by its attributes
├── Money (amount, currency)
├── Address (street, city, zip)

Domain Event: Something that happened in the domain
├── AccountCreated
├── MoneyDeposited
└── PaymentCompleted
```

### Implementation

```java
// Aggregate Root
@Aggregate
public class AccountAggregate {

    @AggregateIdentifier
    private UUID accountId;
    private AccountNumber accountNumber;
    private Money balance;
    private AccountStatus status;
    private OwnerId ownerId;

    @CommandHandler
    public AccountAggregate(CreateAccountCommand command) {
        // Business rule
        if (command.getInitialBalance().isNegative()) {
            throw new IllegalStateException("Initial balance cannot be negative");
        }

        // Domain event
        AggregateLifecycle.apply(new AccountCreatedEvent(
            UUID.randomUUID(),
            command.getAccountNumber(),
            command.getOwnerId(),
            command.getInitialBalance(),
            LocalDateTime.now()
        ));
    }

    @EventSourcingHandler
    public void on(AccountCreatedEvent event) {
        this.accountId = event.accountId();
        this.accountNumber = new AccountNumber(event.accountNumber());
        this.balance = Money.of(event.initialBalance());
        this.status = AccountStatus.ACTIVE;
        this.ownerId = new OwnerId(event.ownerId());
    }
}

// Value Object
public record Money(BigDecimal amount, String currency) {
    public static Money of(BigDecimal amount) {
        return new Money(amount, "USD");
    }
    
    public Money add(Money other) {
        if (!this.currency.equals(other.currency)) {
            throw new IllegalArgumentException("Currency mismatch");
        }
        return new Money(this.amount.add(other.amount), this.currency);
    }
}
```

---

## Microservices Patterns Summary

| Pattern | Problem It Solves | When to Use |
|---------|-------------------|-------------|
| **Event Sourcing** | Need complete audit trail | Banking, compliance, undo/redo |
| **CQRS** | Read/write performance mismatch | Complex domains, high read load |
| **Saga** | Distributed transactions | Multi-service workflows |
| **Circuit Breaker** | Cascading failures | Service-to-service calls |
| **API Gateway** | Cross-cutting concerns | All microservices |
| **Service Discovery** | Dynamic service locations | Containerized services |
| **Distributed Tracing** | Debugging distributed systems | Any microservices architecture |
| **Event Streaming** | Asynchronous communication | Decoupled services |
| **DDD** | Complex business domains | Enterprise applications |

---

## Decision Framework

```
Do you need an audit trail?
  ├─ Yes → Event Sourcing
  └─ No → Continue

Do read and write patterns differ significantly?
  ├─ Yes → CQRS
  └─ No → Continue

Do you need distributed transactions?
  ├─ Yes → Saga Pattern
  └─ No → Continue

Do services call each other directly?
  ├─ Yes → Circuit Breaker
  └─ No → Continue

Do you have multiple clients with different data needs?
  ├─ Yes → API Gateway + GraphQL
  └─ No → REST is fine
```

---

## Common Mistakes

1. **Using Event Sourcing everywhere**: Only use when audit trail is critical
2. **Ignoring eventual consistency**: Design for it, don't fight it
3. **Over-engineering**: Start simple, add complexity when needed
4. **Ignoring observability**: You can't fix what you can't see
5. **Skipping circuit breakers**: One bad service can bring down everything

---

## Further Reading

- "Domain-Driven Design" by Eric Evans
- "Building Microservices" by Sam Newman
- "Designing Data-Intensive Applications" by Martin Kleppmann
- "Enterprise Integration Patterns" by Gregor Hohpe
- "Release It!" by Michael Nygard
