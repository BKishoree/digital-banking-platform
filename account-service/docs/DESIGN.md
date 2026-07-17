# Account Service Documentation

## Overview

The Account Service manages account lifecycle, balances, and ownership using Event Sourcing and CQRS.

## Design Decisions

### Why Event Sourcing?

- Complete audit trail (banking requirement)
- Time-travel debugging
- Event replay for recovery
- Natural fit for financial transactions

### Why CQRS?

- Different read/write patterns
- Writes: Complex business rules, validation
- Reads: Simple queries, reports, dashboards
- Independent scaling

### Why GraphQL?

- Multiple client types (web, mobile, admin)
- Flexible data queries
- Real-time subscriptions
- Single endpoint

## Event Sourcing Implementation

### Event Types

| Event | Description |
|-------|-------------|
| `AccountCreatedEvent` | New account created |
| `MoneyDepositedEvent` | Deposit made |
| `MoneyWithdrawnEvent` | Withdrawal made |
| `AccountFrozenEvent` | Account frozen |
| `AccountClosedEvent` | Account closed |

### Aggregate Design

```java
@Aggregate
public class AccountAggregate {
    @AggregateIdentifier
    private UUID accountId;
    private BigDecimal balance;
    private AccountStatus status;
    
    // Business rules enforced here
    @CommandHandler
    public void handle(WithdrawMoneyCommand command) {
        if (status != AccountStatus.ACTIVE) {
            throw new IllegalStateException("Account is not active");
        }
        if (balance.compareTo(command.getAmount()) < 0) {
            throw new IllegalStateException("Insufficient funds");
        }
        // Apply event
    }
}
```

### Read Model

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

## GraphQL Design

### Query Optimization

- DataLoader for N+1 problem
- Pagination for large datasets
- Field selection by client

### Subscription Design

- WebSocket-based real-time updates
- Per-user notification queues
- Topic-based broadcasts

## Monitoring

- **Business Metrics**: Account count, transaction volume
- **Technical Metrics**: Query latency, event processing time
- **Tracing**: Full request tracing with Zipkin

## Data Consistency

- **Eventual Consistency**: Read model updated asynchronously
- **Consistency Window**: < 100ms typically
- **Conflict Resolution**: Last-write-wins for read model
