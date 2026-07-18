package com.bank.fraud.engine;

import com.bank.fraud.model.RuleResult;
import com.bank.fraud.model.TransactionDto;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Component
public class RuleEngine {

    private static final BigDecimal HIGH_AMOUNT_THRESHOLD = BigDecimal.valueOf(10000);
    private static final List<String> HIGH_RISK_COUNTRIES = List.of("NK", "IR", "CU");

    public List<RuleResult> evaluate(TransactionDto transaction) {
        List<RuleResult> results = new ArrayList<>();

        checkHighAmount(transaction, results);
        checkHighRiskCountry(transaction, results);
        checkUnusualMerchant(transaction, results);

        return results;
    }

    private void checkHighAmount(TransactionDto transaction, List<RuleResult> results) {
        if (transaction.getAmount().compareTo(HIGH_AMOUNT_THRESHOLD) > 0) {
            double score = Math.min(50.0, transaction.getAmount()
                    .divide(HIGH_AMOUNT_THRESHOLD)
                    .multiply(BigDecimal.valueOf(10))
                    .doubleValue());
            results.add(new RuleResult("HIGH_AMOUNT", score,
                    "Transaction amount exceeds threshold"));
        }
    }

    private void checkHighRiskCountry(TransactionDto transaction, List<RuleResult> results) {
        if (transaction.getCountry() != null &&
                HIGH_RISK_COUNTRIES.contains(transaction.getCountry().toUpperCase())) {
            results.add(new RuleResult("HIGH_RISK_COUNTRY", 40.0,
                    "Transaction from high-risk country: " + transaction.getCountry()));
        }
    }

    private void checkUnusualMerchant(TransactionDto transaction, List<RuleResult> results) {
        if (transaction.getMerchant() != null &&
                transaction.getMerchant().toLowerCase().contains("crypto")) {
            results.add(new RuleResult("CRYPTO_MERCHANT", 25.0,
                    "Transaction with cryptocurrency merchant"));
        }
    }
}
