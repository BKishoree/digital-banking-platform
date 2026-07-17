# Payment Service Documentation

## Overview

The Payment Service handles payment processing using the Saga Pattern for distributed transactions.

## Design Decisions

### Why Saga Pattern?

- Distributed transactions across multiple accounts
- No single database transaction possible
- Automatic compensation on failure
- Eventual consistency acceptable

### Why Orchestration over Choreography?

- Easier to understand and debug
- Centralized flow control
- Better error handling
- Single point of monitoring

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

## Payment States

```
INITIATED → PROCESSING → COMPLETED
                │
                └─▶ FAILED → COMPENSATING → CANCELLED
```

## Idempotency

- All operations are idempotent
- Payment ID used for deduplication
- Safe to retry failed operations

## Error Handling

| Error | Action |
|-------|--------|
| Account not found | Fail payment |
| Insufficient funds | Fail payment |
| Network timeout | Retry 3 times |
| Service down | Circuit breaker → Queue |

## Monitoring

- **Saga Metrics**: Completion rate, compensation rate
- **Latency**: End-to-end payment processing time
- **Queue Depth**: Pending payments
