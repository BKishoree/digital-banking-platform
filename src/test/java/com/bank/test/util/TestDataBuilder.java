package com.bank.test.util;

import com.bank.account.model.Account;
import com.bank.account.model.AccountStatus;
import com.bank.payment.model.Payment;
import com.bank.payment.model.PaymentStatus;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public final class TestDataBuilder {

    private TestDataBuilder() {}

    // ===========================
    // Account Test Data
    // ===========================

    public static Account.AccountBuilder anAccount() {
        return Account.builder()
                .id(UUID.randomUUID())
                .accountNumber("ACC-" + RandomStringUtils.randomNumeric(6))
                .ownerId("user-" + RandomStringUtils.randomAlphabetic(8))
                .balance(BigDecimal.valueOf(1000 + Math.random() * 9000))
                .currency("USD")
                .status(AccountStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now());
    }

    public static Account aSavedAccount() {
        return anAccount().build();
    }

    public static Account anInactiveAccount() {
        return anAccount()
                .status(AccountStatus.INACTIVE)
                .build();
    }

    public static Account aFrozenAccount() {
        return anAccount()
                .status(AccountStatus.FROZEN)
                .build();
    }

    public static Account anAccountWithBalance(BigDecimal balance) {
        return anAccount()
                .balance(balance)
                .build();
    }

    // ===========================
    // Payment Test Data
    // ===========================

    public static Payment.PaymentBuilder aPayment() {
        return Payment.builder()
                .id(UUID.randomUUID())
                .fromAccountId(UUID.randomUUID())
                .toAccountId(UUID.randomUUID())
                .amount(BigDecimal.valueOf(100 + Math.random() * 900))
                .currency("USD")
                .status(PaymentStatus.INITIATED)
                .initiatedAt(LocalDateTime.now());
    }

    public static Payment aSavedPayment() {
        return aPayment().build();
    }

    public static Payment aCompletedPayment() {
        return aPayment()
                .status(PaymentStatus.COMPLETED)
                .completedAt(LocalDateTime.now())
                .build();
    }

    public static Payment aFailedPayment() {
        return aPayment()
                .status(PaymentStatus.FAILED)
                .failedAt(LocalDateTime.now())
                .failureReason("Insufficient funds")
                .build();
    }

    // ===========================
    // Request Test Data
    // ===========================

    public static com.bank.account.dto.CreateAccountRequest aCreateAccountRequest() {
        return new com.bank.account.dto.CreateAccountRequest(
                "ACC-" + RandomStringUtils.randomNumeric(6),
                "user-" + RandomStringUtils.randomAlphabetic(8),
                BigDecimal.valueOf(1000)
        );
    }

    public static com.bank.payment.dto.CreatePaymentRequest aCreatePaymentRequest() {
        return com.bank.payment.dto.CreatePaymentRequest.builder()
                .fromAccountId(UUID.randomUUID())
                .toAccountId(UUID.randomUUID())
                .amount(BigDecimal.valueOf(500))
                .currency("USD")
                .description("Test payment")
                .build();
    }

    // ===========================
    // Event Test Data
    // ===========================

    public static com.bank.account.event.AccountCreatedEvent anAccountCreatedEvent() {
        return new com.bank.account.event.AccountCreatedEvent(
                UUID.randomUUID(),
                "ACC-" + RandomStringUtils.randomNumeric(6),
                "user-" + RandomStringUtils.randomAlphabetic(8),
                BigDecimal.valueOf(1000),
                LocalDateTime.now()
        );
    }

    public static com.bank.account.event.MoneyDepositedEvent aMoneyDepositedEvent(UUID accountId) {
        return new com.bank.account.event.MoneyDepositedEvent(
                accountId,
                BigDecimal.valueOf(500),
                "Test deposit",
                BigDecimal.valueOf(1500),
                LocalDateTime.now()
        );
    }

    public static com.bank.account.event.MoneyWithdrawnEvent aMoneyWithdrawnEvent(UUID accountId) {
        return new com.bank.account.event.MoneyWithdrawnEvent(
                accountId,
                BigDecimal.valueOf(200),
                BigDecimal.valueOf(800),
                LocalDateTime.now()
        );
    }

    // ===========================
    // GraphQL Test Data
    // ===========================

    public static String getAccountQuery(UUID id) {
        return String.format("""
                query {
                    getAccount(id: "%s") {
                        id
                        accountNumber
                        balance
                        status
                    }
                }
                """, id);
    }

    public static String createAccountMutation(String accountNumber, String ownerId, BigDecimal balance) {
        return String.format("""
                mutation {
                    createAccount(
                        accountNumber: "%s"
                        ownerId: "%s"
                        initialBalance: %s
                    ) {
                        id
                        accountNumber
                        balance
                    }
                }
                """, accountNumber, ownerId, balance);
    }

    public static String depositMutation(UUID accountId, BigDecimal amount) {
        return String.format("""
                mutation {
                    deposit(
                        accountId: "%s"
                        amount: %s
                        description: "Test deposit"
                    ) {
                        id
                        balance
                    }
                }
                """, accountId, amount);
    }

    // ===========================
    // Helper Methods
    // ===========================

    public static void assertAccountFields(Account account) {
        assert account.getId() != null : "Account ID should not be null";
        assert account.getAccountNumber() != null : "Account number should not be null";
        assert account.getBalance() != null : "Balance should not be null";
        assert account.getStatus() != null : "Status should not be null";
    }

    public static void assertPaymentFields(Payment payment) {
        assert payment.getId() != null : "Payment ID should not be null";
        assert payment.getAmount() != null : "Amount should not be null";
        assert payment.getStatus() != null : "Status should not be null";
    }
}
