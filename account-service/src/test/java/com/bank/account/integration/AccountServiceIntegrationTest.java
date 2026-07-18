package com.bank.account.integration;

import com.bank.account.dto.CreateAccountRequest;
import com.bank.account.model.Account;
import com.bank.account.model.AccountStatus;
import com.bank.account.service.AccountService;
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
@DisplayName("Account Service Integration Tests")
class AccountServiceIntegrationTest {

    @Autowired
    private AccountService accountService;

    @Test
    @DisplayName("Should create and retrieve account")
    void shouldCreateAndRetrieveAccount() {
        // Given
        CreateAccountRequest request = CreateAccountRequest.builder()
                .accountNumber("INT-001")
                .ownerId("user-int")
                .initialBalance(BigDecimal.valueOf(1000))
                .build();

        // When
        Account created = accountService.createAccount(request);

        // Then
        assertThat(created).isNotNull();
        assertThat(created.getId()).isNotNull();
    }

    @Test
    @DisplayName("Should deposit and withdraw from account")
    void shouldDepositAndWithdrawFromAccount() {
        // Given
        CreateAccountRequest request = CreateAccountRequest.builder()
                .accountNumber("INT-002")
                .ownerId("user-int2")
                .initialBalance(BigDecimal.valueOf(1000))
                .build();
        Account account = accountService.createAccount(request);

        // When
        accountService.deposit(account.getId(), BigDecimal.valueOf(500), "Test deposit");
        Account afterDeposit = accountService.getAccount(account.getId());

        // Then
        assertThat(afterDeposit.getBalance()).isEqualByComparingTo(BigDecimal.valueOf(1500));

        // When
        accountService.withdraw(account.getId(), BigDecimal.valueOf(200));
        Account afterWithdraw = accountService.getAccount(account.getId());

        // Then
        assertThat(afterWithdraw.getBalance()).isEqualByComparingTo(BigDecimal.valueOf(1300));
    }

    @Test
    @DisplayName("Should freeze account")
    void shouldFreezeAccount() {
        // Given
        CreateAccountRequest request = CreateAccountRequest.builder()
                .accountNumber("INT-003")
                .ownerId("user-int3")
                .initialBalance(BigDecimal.valueOf(1000))
                .build();
        Account account = accountService.createAccount(request);

        // When
        accountService.freezeAccount(account.getId());

        // Then
        Account frozen = accountService.getAccount(account.getId());
        assertThat(frozen.getStatus()).isEqualTo(AccountStatus.FROZEN);
    }
}
