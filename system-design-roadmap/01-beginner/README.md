# Beginner Level - Fundamentals

## Overview

Master the building blocks before tackling system design.

---

## 1. Programming Fundamentals

### 1.1 OOP Concepts

| Concept | Description | Example |
|---------|-------------|---------|
| **Encapsulation** | Bundle data + methods, hide internal state | Private fields, public getters |
| **Abstraction** | Show only essential features | Interface, Abstract class |
| **Inheritance** | Reuse code via parent-child relationships | `class Dog extends Animal` |
| **Polymorphism** | Same interface, different implementations | `Animal.makeSound()` → Dog, Cat |

```java
// Encapsulation
public class Account {
    private BigDecimal balance;  // hidden
    
    public BigDecimal getBalance() {  // controlled access
        return balance;
    }
}

// Abstraction
public interface PaymentProcessor {
    void processPayment(BigDecimal amount);
}

// Inheritance
public class CreditCardProcessor implements PaymentProcessor {
    @Override
    public void processPayment(BigDecimal amount) {
        // credit card logic
    }
}

// Polymorphism
PaymentProcessor processor = new CreditCardProcessor();
processor.processPayment(BigDecimal.valueOf(100));
```

### 1.2 Data Structures

| Structure | Use Case | Time Complexity |
|-----------|----------|-----------------|
| **Array** | Indexed access | O(1) access, O(n) insert |
| **Linked List** | Frequent insert/delete | O(1) insert, O(n) access |
| **Stack** | LIFO operations | O(1) push/pop |
| **Queue** | FIFO operations | O(1) enqueue/dequeue |
| **HashMap** | Key-value lookup | O(1) average |
| **Tree** | Hierarchical data | O(log n) balanced |
| **Graph** | Relationships | Varies |

### 1.3 Algorithms

| Category | Algorithms | Purpose |
|----------|------------|---------|
| **Sorting** | QuickSort, MergeSort, HeapSort | Order data |
| **Searching** | Binary Search, BFS, DFS | Find data |
| **Dynamic Programming** | Memoization, Tabulation | Optimize subproblems |
| **Greedy** | Dijkstra, Prim's | Local optimal → global optimal |

---

## 2. Networking Basics

### 2.1 OSI Model

```
Layer 7: Application    → HTTP, FTP, SMTP
Layer 6: Presentation   → Encryption, Compression
Layer 5: Session        → Sessions, Authentication
Layer 4: Transport      → TCP, UDP
Layer 3: Network        → IP, Routing
Layer 2: Data Link      → MAC, Ethernet
Layer 1: Physical       → Cables, Signals
```

### 2.2 HTTP Methods

| Method | Purpose | Idempotent | Safe |
|--------|---------|------------|------|
| GET | Read resource | Yes | Yes |
| POST | Create resource | No | No |
| PUT | Update/Replace | Yes | No |
| PATCH | Partial update | No | No |
| DELETE | Remove resource | Yes | No |

### 2.3 HTTP Status Codes

| Code | Meaning | When to Use |
|------|---------|-------------|
| 200 | OK | Success |
| 201 | Created | Resource created |
| 204 | No Content | Success, no body |
| 400 | Bad Request | Invalid input |
| 401 | Unauthorized | Not authenticated |
| 403 | Forbidden | Not authorized |
| 404 | Not Found | Resource doesn't exist |
| 500 | Internal Error | Server error |

### 2.4 REST Principles

1. **Client-Server** - Separation of concerns
2. **Stateless** - No session state on server
3. **Cacheable** - Responses must define cacheability
4. **Uniform Interface** - Standard HTTP methods
5. **Layered System** - Client doesn't know direct connection

---

## 3. Databases

### 3.1 SQL Fundamentals

```sql
-- DDL (Data Definition Language)
CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- DML (Data Manipulation Language)
INSERT INTO users (name, email) VALUES ('John', 'john@example.com');
SELECT * FROM users WHERE id = 1;
UPDATE users SET name = 'Jane' WHERE id = 1;
DELETE FROM users WHERE id = 1;

-- Joins
SELECT o.*, u.name
FROM orders o
JOIN users u ON o.user_id = u.id;

-- Indexes
CREATE INDEX idx_users_email ON users(email);
```

### 3.2 SQL vs NoSQL

| Feature | SQL | NoSQL |
|---------|-----|-------|
| Structure | Tables (rows/columns) | Documents, Key-Value, Graph |
| Schema | Fixed schema | Dynamic schema |
| Scaling | Vertical (bigger machine) | Horizontal (more machines) |
| ACID | Full ACID support | Eventually consistent |
| Examples | PostgreSQL, MySQL | MongoDB, Redis, Cassandra |

### 3.3 When to Use What

| Use Case | Recommendation |
|----------|----------------|
| Financial data | SQL (ACID required) |
| User profiles | NoSQL (flexible schema) |
| Session data | Redis (fast reads) |
| Product catalog | MongoDB (document model) |
| Social graph | Neo4j (graph queries) |
| Time-series data | InfluxDB (time-optimized) |

---

## 4. Version Control (Git)

### 4.1 Essential Commands

```bash
# Setup
git init
git clone <url>

# Basic Workflow
git add .                    # Stage changes
git commit -m "message"      # Commit changes
git push origin main         # Push to remote
git pull origin main         # Pull from remote

# Branching
git branch feature           # Create branch
git checkout feature         # Switch branch
git merge feature            # Merge branch
git branch -d feature        # Delete branch

# History
git log --oneline            # View history
git diff                     # See changes
git blame file.java          # Who changed what
```

### 4.2 Branching Strategy

```
main (production)
├── develop (integration)
│   ├── feature/login
│   ├── feature/payment
│   └── feature/notification
├── release/v1.0
└── hotfix/critical-bug
```

---

## 5. Basic System Design Concepts

### 5.1 Client-Server Architecture

```
┌─────────────┐         ┌─────────────┐
│   Client    │ ◀─────▶ │   Server    │
│  (Browser)  │  HTTP   │  (Backend)  │
└─────────────┘         └──────┬──────┘
                               │
                          ┌────▼────┐
                          │ Database│
                          └─────────┘
```

### 5.2 Three-Tier Architecture

```
┌─────────────────────────────────────┐
│        Presentation Tier            │
│         (Frontend/UI)               │
└──────────────────┬──────────────────┘
                   │
┌──────────────────▼──────────────────┐
│        Application Tier             │
│         (Business Logic)            │
└──────────────────┬──────────────────┘
                   │
┌──────────────────▼──────────────────┐
│          Data Tier                  │
│         (Database)                  │
└─────────────────────────────────────┘
```

### 5.3 Key Metrics

| Metric | Definition | Target |
|--------|------------|--------|
| **Latency** | Time for one request | < 200ms |
| **Throughput** | Requests per second | Varies |
| **Availability** | Uptime percentage | 99.9%+ |
| **Scalability** | Handle increased load | Horizontal |

---

## Beginner Projects

| Project | Skills Learned |
|---------|----------------|
| TODO App | CRUD, Auth, Database |
| Blog Platform | REST API, File Upload |
| URL Shortener | Hashing, Redirects |
| Chat App | WebSockets, Real-time |

---

## Checklist

- [ ] OOP concepts understood
- [ ] Can write SQL queries
- [ ] Understand HTTP/REST
- [ ] Git workflow mastered
- [ ] Built 2-3 beginner projects
