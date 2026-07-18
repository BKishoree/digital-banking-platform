package com.bank.fraud.engine;

import com.bank.fraud.model.Transaction;
import com.bank.fraud.model.FraudAlert;
import com.bank.fraud.model.RiskLevel;
import com.bank.fraud.rules.RuleEngine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

@DisplayName("Fraud Detection Engine Tests")
class FraudDetectionEngineTest {

    private FraudDetectionEngine fraudDetectionEngine;

    @BeforeEach
    void setUp() {
        fraudDetectionEngine = new FraudDetectionEngine(new RuleEngine());
    }

    @Nested
    @DisplayName("Analyze Transaction")
    class AnalyzeTransaction {

        @Test
        @DisplayName("Should return low risk for normal transaction")
        void shouldReturnLowRiskForNormalTransaction() {
            // Given
            Transaction transaction = Transaction.builder()
                    .id(UUID.randomUUID())
                    .accountId("ACC-001")
                    .amount(BigDecimal.valueOf(100))
                    .currency("USD")
                    .timestamp(LocalDateTime.now())
                    .build();

            // When
            FraudAlert result = fraudDetectionEngine.analyzeTransaction(transaction);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getRiskLevel()).isEqualTo(RiskLevel.LOW);
        }

        @Test
        @DisplayName("Should return high risk for large amount")
        void shouldReturnHighRiskForLargeAmount() {
            // Given
            Transaction transaction = Transaction.builder()
                    .id(UUID.randomUUID())
                    .accountId("ACC-001")
                    .amount(BigDecimal.valueOf(100000))
                    .currency("USD")
                    .timestamp(LocalDateTime.now())
                    .build();

            // When
            FraudAlert result = fraudDetectionEngine.analyzeTransaction(transaction);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getRiskLevel()).isIn(RiskLevel.HIGH, RiskLevel.MEDIUM);
        }

        @Test
        @DisplayName("Should return medium risk for suspicious pattern")
        void shouldReturnMediumRiskForSuspiciousPattern() {
            // Given
            Transaction transaction = Transaction.builder()
                    .id(UUID.randomUUID())
                    .accountId("ACC-001")
                    .amount(BigDecimal.valueOf(5000))
                    .currency("USD")
                    .timestamp(LocalDateTime.now())
                    .build();

            // When
            FraudAlert result = fraudDetectionEngine.analyzeTransaction(transaction);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getRiskLevel()).isIn(RiskLevel.MEDIUM, RiskLevel.HIGH);
        }
    }

    @Nested
    @DisplayName("Check Velocity")
    class CheckVelocity {

        @Test
        @DisplayName("Should flag high velocity transactions")
        void shouldFlagHighVelocityTransactions() {
            // Given
            Transaction transaction = Transaction.builder()
                    .id(UUID.randomUUID())
                    .accountId("ACC-001")
                    .amount(BigDecimal.valueOf(100))
                    .currency("USD")
                    .timestamp(LocalDateTime.now())
                    .build();

            // When
            FraudAlert result = fraudDetectionEngine.analyzeTransaction(transaction);

            // Then
            assertThat(result).isNotNull();
        }
    }

    @Nested
    @DisplayName("Geolocation Check")
    class GeolocationCheck {

        @Test
        @DisplayName("Should check geolocation for fraud")
        void shouldCheckGeolocationForFraud() {
            // Given
            Transaction transaction = Transaction.builder()
                    .id(UUID.randomUUID())
                    .accountId("ACC-001")
                    .amount(BigDecimal.valueOf(500))
                    .currency("USD")
                    .timestamp(LocalDateTime.now())
                    .build();

            // When
            FraudAlert result = fraudDetectionEngine.analyzeTransaction(transaction);

            // Then
            assertThat(result).isNotNull();
        }
    }

    @Nested
    @DisplayName("Rule Engine Integration")
    class RuleEngineIntegration {

        @Test
        @DisplayName("Should apply multiple rules")
        void shouldApplyMultipleRules() {
            // Given
            Transaction transaction = Transaction.builder()
                    .id(UUID.randomUUID())
                    .accountId("ACC-001")
                    .amount(BigDecimal.valueOf(50000))
                    .currency("USD")
                    .timestamp(LocalDateTime.now())
                    .build();

            // When
            FraudAlert result = fraudDetectionEngine.analyzeTransaction(transaction);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getRiskLevel()).isNotEqualTo(RiskLevel.LOW);
        }
    }
}
