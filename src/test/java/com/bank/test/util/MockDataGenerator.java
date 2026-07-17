package com.bank.test.util;

import com.bank.account.model.Account;
import com.bank.account.model.AccountStatus;
import com.bank.payment.model.Payment;
import com.bank.payment.model.PaymentStatus;
import com.bank.fraud.model.FraudScore;
import com.bank.fraud.model.RiskLevel;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class MockDataGenerator {

    private MockDataGenerator() {}

    public static List<Account> generateAccounts(int count) {
        List<Account> accounts = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            accounts.add(TestDataBuilder.anAccount()
                    .accountNumber("ACC-" + String.format("%06d", i))
                    .build());
        }
        return accounts;
    }

    public static List<Payment> generatePayments(int count) {
        List<Payment> payments = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            payments.add(TestDataBuilder.aPayment()
                    .amount(BigDecimal.valueOf(100 + i * 50))
                    .build());
        }
        return payments;
    }

    public static FraudScore generateLowRiskScore() {
        return FraudScore.builder()
                .transactionId(UUID.randomUUID())
                .score(15.0)
                .riskLevel(RiskLevel.LOW)
                .analyzedAt(LocalDateTime.now())
                .build();
    }

    public static FraudScore generateHighRiskScore() {
        return FraudScore.builder()
                .transactionId(UUID.randomUUID())
                .score(85.0)
                .riskLevel(RiskLevel.CRITICAL)
                .analyzedAt(LocalDateTime.now())
                .build();
    }

    public static String generateRandomAccountNumber() {
        return "ACC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    public static String generateRandomEmail() {
        return "user-" + UUID.randomUUID().toString().substring(0, 8) + "@test.com";
    }

    public static BigDecimal generateRandomAmount() {
        return BigDecimal.valueOf(10 + Math.random() * 9990);
    }
}
