package com.bank.fraud.engine;

import com.bank.fraud.model.FraudScore;
import com.bank.fraud.model.RiskLevel;
import com.bank.fraud.model.RuleResult;
import com.bank.fraud.model.TransactionDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class FraudDetectionEngine {

    private final RuleEngine ruleEngine;

    public FraudScore analyzeTransaction(TransactionDto transaction) {
        log.info("Analyzing transaction: {}", transaction.getTransactionId());

        List<RuleResult> ruleResults = ruleEngine.evaluate(transaction);

        double totalScore = ruleResults.stream()
                .mapToDouble(RuleResult::getScore)
                .sum();

        totalScore = Math.min(totalScore, 100.0);

        RiskLevel riskLevel = determineRiskLevel(totalScore);

        FraudScore fraudScore = FraudScore.builder()
                .transactionId(transaction.getTransactionId())
                .score(totalScore)
                .riskLevel(riskLevel)
                .ruleResults(ruleResults)
                .analyzedAt(LocalDateTime.now())
                .build();

        if (riskLevel == RiskLevel.HIGH || riskLevel == RiskLevel.CRITICAL) {
            triggerFraudAlert(transaction, fraudScore);
        }

        return fraudScore;
    }

    private RiskLevel determineRiskLevel(double score) {
        if (score <= 30) return RiskLevel.LOW;
        if (score <= 60) return RiskLevel.MEDIUM;
        if (score <= 80) return RiskLevel.HIGH;
        return RiskLevel.CRITICAL;
    }

    private void triggerFraudAlert(TransactionDto transaction, FraudScore fraudScore) {
        log.warn("Fraud alert triggered for transaction: {}, Score: {}",
                transaction.getTransactionId(), fraudScore.getScore());
    }
}
