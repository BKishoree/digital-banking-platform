package com.bank.payment.integration;

import com.bank.account.dto.CreateAccountRequest;
import com.bank.account.model.Account;
import com.bank.account.service.AccountService;
import com.bank.payment.dto.InitiatePaymentRequest;
import com.bank.payment.model.Payment;
import com.bank.payment.model.PaymentStatus;
import com.bank.payment.service.PaymentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@DisplayName("Payment Flow Integration Tests")
class PaymentFlowIntegrationTest {

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private AccountService accountService;

    private Account sourceAccount;
    private Account destinationAccount;

    @BeforeEach
    void setUp() {
        sourceAccount = accountService.createAccount(
                CreateAccountRequest.builder()
                        .accountNumber("SRC-001")
                        .ownerId("user-src")
                        .initialBalance(BigDecimal.valueOf(10000))
                        .build()
        );

        destinationAccount = accountService.createAccount(
                CreateAccountRequest.builder()
                        .accountNumber("DST-001")
                        .ownerId("user-dst")
                        .initialBalance(BigDecimal.valueOf(1000))
                        .build()
        );
    }

    @Test
    @DisplayName("Should complete full payment flow")
    void shouldCompleteFullPaymentFlow() {
        // When
        Payment payment = paymentService.initiatePayment(
                sourceAccount.getId(),
                destinationAccount.getId(),
                BigDecimal.valueOf(500),
                "USD"
        );

        // Then
        assertThat(payment).isNotNull();
        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.PENDING);
    }

    @Test
    @DisplayName("Should process payment between accounts")
    void shouldProcessPaymentBetweenAccounts() {
        // When
        Payment payment = paymentService.initiatePayment(
                sourceAccount.getId(),
                destinationAccount.getId(),
                BigDecimal.valueOf(200),
                "USD"
        );

        Payment processed = paymentService.processPayment(payment.getId());

        // Then
        assertThat(processed).isNotNull();
    }

    @Test
    @DisplayName("Should cancel payment")
    void shouldCancelPayment() {
        // Given
        Payment payment = paymentService.initiatePayment(
                sourceAccount.getId(),
                destinationAccount.getId(),
                BigDecimal.valueOf(100),
                "USD"
        );

        // When
        paymentService.cancelPayment(payment.getId());

        // Then
        Payment cancelled = paymentService.getPayment(payment.getId());
        assertThat(cancelled.getStatus()).isEqualTo(PaymentStatus.CANCELLED);
    }
}
