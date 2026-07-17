# Fraud Detection Service Documentation

## Overview

The Fraud Detection Service provides real-time transaction analysis to detect fraudulent activities.

## Design Decisions

### Why Multiple Detection Methods?

- No single method catches all fraud
- Different fraud types require different approaches
- Composite scoring improves accuracy

### Detection Methods

| Method | Purpose | Accuracy |
|--------|---------|----------|
| Rule Engine | Known patterns | High for known fraud |
| ML Model | Anomaly detection | High for new patterns |
| Velocity | Frequency analysis | Medium |
| Geolocation | Location anomalies | Medium |

## Risk Scoring

### Score Calculation

```
Overall Score = (Rule Score × 0.3) + 
                (ML Score × 0.4) + 
                (Velocity Score × 0.15) + 
                (Geo Score × 0.15)
```

### Risk Levels

| Score | Level | Action |
|-------|-------|--------|
| 0-30 | LOW | Allow |
| 31-60 | MEDIUM | Allow + Log |
| 61-80 | HIGH | Flag for Review |
| 81-100 | CRITICAL | Block + Alert |

## Rule Engine

### Rule Examples

```yaml
rules:
  - name: high-amount
    condition: amount > 10000
    action: FLAG
    score: 20
    
  - name: rapid-transactions
    condition: count_in_5min > 5
    action: FLAG
    score: 30
    
  - name: international
    condition: country not in [US, CA, UK]
    action: FLAG
    score: 15
```

## ML Integration

### Spring AI

- Anomaly detection using pre-trained models
- Feature extraction from transaction data
- Real-time inference

## Monitoring

- **Detection Rate**: Transactions analyzed per second
- **Accuracy**: True/false positives
- **Latency**: Analysis time per transaction
