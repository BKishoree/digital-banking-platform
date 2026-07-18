package com.bank.fraud.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FraudScore {

    private UUID transactionId;
    private Double score;
    private RiskLevel riskLevel;
    private List<RuleResult> ruleResults;
    private LocalDateTime analyzedAt;
}
