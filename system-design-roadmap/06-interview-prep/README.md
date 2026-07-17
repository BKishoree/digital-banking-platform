# Quick Reference & Interview Prep

## System Design Interview Cheat Sheet

---

## 1. Design Framework (4 Steps)

```
Step 1: Requirements Clarification
├── Functional requirements
├── Non-functional requirements
├── Scale estimates
└── Constraints

Step 2: High-Level Design
├── Main components
├── Data flow
├── API design
└── Database schema

Step 3: Deep Dive
├── Core algorithms
├── Data models
├── Scaling strategy
└── Trade-offs

Step 4: Wrap Up
├── Monitoring
├── Failure handling
├── Future improvements
└── Cost estimation
```

---

## 2. Common System Design Questions

| Question | Key Concepts |
|----------|--------------|
| Design URL Shortener | Hashing, Redirects, Analytics |
| Design Rate Limiter | Token Bucket, Redis |
| Design Key-Value Store | Consistent Hashing, Replication |
| Design Unique ID Generator | Snowflake, UUID |
| Design News Feed | Fan-out, Pull vs Push |
| Design Chat System | WebSockets, Message Queue |
| Design Search Autocomplete | Trie, Caching |
| Design Web Crawler | BFS, Politeness |
| Design Notification System | Message Queue, Multiple Channels |
| Design Payment System | Idempotency, Consistency |

---

## 3. Capacity Estimation

### Storage Calculator

```
Users: 100M
DAU: 10M
Requests/day: 100M
Average request size: 1KB

Daily storage: 100M × 1KB = 100GB
Monthly: 100GB × 30 = 3TB
Yearly: 3TB × 12 = 36TB
```

### Bandwidth Calculator

```
Read: 100M requests/day = 1,157 requests/second
Write: 10M requests/day = 116 requests/second

Read bandwidth: 1,157 × 1KB = 1.15 MB/s
Write bandwidth: 116 × 1KB = 0.12 MB/s
```

---

## 4. API Design

### RESTful API

```http
GET    /api/v1/accounts          # List accounts
GET    /api/v1/accounts/:id      # Get account
POST   /api/v1/accounts          # Create account
PUT    /api/v1/accounts/:id      # Update account
DELETE /api/v1/accounts/:id      # Delete account
```

### GraphQL

```graphql
type Query {
  account(id: ID!): Account
  accounts(first: Int, after: String): AccountConnection
}

type Mutation {
  createAccount(input: CreateAccountInput!): Account
}
```

---

## 5. Database Decisions

| Use Case | Database | Reason |
|----------|----------|--------|
| User data | PostgreSQL | ACID, Relationships |
| Session data | Redis | Fast reads/writes |
| Product catalog | MongoDB | Flexible schema |
| Time series | InfluxDB | Time-optimized |
| Social graph | Neo4j | Graph queries |
| Search | Elasticsearch | Full-text search |
| Cache | Redis/Memcached | Speed |

---

## 6. Caching Strategies

| Strategy | How It Works | Pros | Cons |
|----------|--------------|------|------|
| Cache-Aside | App manages cache | Flexible | Cache miss penalty |
| Read-Through | Cache reads from DB | Simple | Cache miss latency |
| Write-Through | Cache writes to DB | Consistent | Write latency |
| Write-Behind | Async write to DB | Fast writes | Data loss risk |

---

## 7. Message Queue Use Cases

| Use Case | Pattern | Queue |
|----------|---------|-------|
| Order processing | Async | Kafka |
| Email sending | Retry | RabbitMQ |
| Log aggregation | Streaming | Kafka |
| Task scheduling | Delayed | RabbitMQ |
| Event notification | Pub/Sub | Kafka |

---

## 8. Load Balancing Algorithms

| Algorithm | Description | Best For |
|-----------|-------------|----------|
| Round Robin | Sequential | Equal capacity servers |
| Least Connections | Fewest active | Varying request times |
| IP Hash | Same client same server | Session persistence |
| Weighted | Capacity-based | Mixed server sizes |

---

## 9. Consistency Patterns

| Pattern | Description | Trade-off |
|---------|-------------|-----------|
| Strong | Always latest | Performance |
| Eventual | Eventually consistent | Availability |
| Causal | Causal ordering | Complexity |

---

## 10. Scaling Strategies

```
Vertical Scaling (Scale Up):
+ Simple
+ No code changes
- Hardware limits
- Single point of failure

Horizontal Scaling (Scale Out):
+ No hardware limits
+ Fault tolerant
- More complex
- Data consistency
```

---

## 11. Common Interview Topics

### Hot Topics 2024
1. Event-Driven Architecture
2. Microservices vs Monolith
3. Kubernetes & Container Orchestration
4. Real-time Systems (WebSockets)
5. Distributed Transactions (Saga)
6. System Design for AI/ML
7. Edge Computing
8. Serverless Architecture

---

## 12. Questions to Ask Interviewer

```
1. What are the scale requirements?
2. What are the consistency requirements?
3. What's the expected read/write ratio?
4. Are there any existing systems to integrate?
5. What's the budget for infrastructure?
6. What are the latency requirements?
7. Is this a greenfield or migration project?
```

---

## 13. Time Allocation (45 min interview)

```
0-5 min:   Clarify requirements
5-15 min:  High-level design
15-35 min: Deep dive
35-45 min: Wrap up, trade-offs, improvements
```

---

## 14. Key Metrics to Know

| Metric | Target | Notes |
|--------|--------|-------|
| Availability | 99.9% = 8.76 hrs/year | "Three nines" |
| Latency P99 | < 500ms | 99% of requests |
| Throughput | Varies | Requests per second |
| Error Rate | < 0.1% | Failed requests |
| RTO | < 1 hour | Recovery time |
| RPO | < 5 minutes | Data loss tolerance |

---

## 15. Resources

### Books
- Designing Data-Intensive Applications
- System Design Interview (Alex Xu)
- Building Microservices

### Websites
- https://github.com/donnemartin/system-design-primer
- https://highscalability.com
- https://martinfowler.com

### Practice
- https://leetcode.com
- https://www.hackerrank.com
- https://excalidraw.com (diagrams)
