# Audit Service Documentation

## Overview

The Audit Service provides a complete audit trail using Event Sourcing.

## Design Decisions

### Why Event Sourcing for Audit?

- Immutable history (regulatory requirement)
- Complete trail of all changes
- Time-travel capability
- Natural fit for compliance

## Event Store

### Schema

```sql
CREATE TABLE domain_event_entry (
  global_index BIGSERIAL PRIMARY KEY,
  event_id VARCHAR(255) NOT NULL,
  aggregate_identifier VARCHAR(255) NOT NULL,
  sequence_number BIGINT NOT NULL,
  payload_type VARCHAR(255) NOT NULL,
  payload BYTEA NOT NULL,
  time_stamp VARCHAR(255) NOT NULL
);
```

### Immutability

- Events are never modified or deleted
- Append-only storage
- Cryptographic hashing for integrity

## Compliance Reports

### Report Types

| Report | Purpose | Frequency |
|--------|---------|-----------|
| Transaction Summary | Daily activity | Daily |
| Suspicious Activity | Fraud alerts | Real-time |
| Account Changes | Account modifications | On-demand |
| User Access | Login/logout tracking | Daily |

## Query Capabilities

- Search by entity type
- Filter by date range
- Full-text search in event data
- Aggregation queries

## Monitoring

- **Event Volume**: Events processed per second
- **Query Latency**: Report generation time
- **Storage Growth**: Event store size
