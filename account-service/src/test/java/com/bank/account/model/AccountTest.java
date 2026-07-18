package com.bank.account.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

@DisplayName("Account Model Tests")
class AccountTest {

    private Account account;

    @BeforeEach
    void setUp() {
        account = Account.builder()
                .id(UUID.randomUUID())
                .accountNumber("ACC-001")
                .ownerId("user-123")
                .balance(BigDecimal.valueOf(1000))
                .currency("USD")
                .status(AccountStatus.ACTIVE)
                .build();
    }

    @Nested
    @DisplayName("Create Account")
    class CreateAccount {

        @Test
        @DisplayName("Should create account with default values")
        void shouldCreateAccountWithDefaultValues() {
            // Given & When
            Account newAccount = new Account();

            // Then
            assertThat(newAccount).isNotNull();
            assertThat(newAccount.getId()).isNull();
            assertThat(newAccount.getAccountNumber()).isNull();
            assertThat(newAccount.getBalance()).isZero();
            assertThat(newAccount.getStatus()).isNull();
        }

        @Test
        @DisplayName("Should create account with builder")
        void shouldCreateAccountWithBuilder() {
            // Given & When
            Account builtAccount = Account.builder()
                    .id(UUID.randomUUID())
                    .accountNumber("ACC-002")
                    .ownerId("user-456")
                    .balance(BigDecimal.valueOf(500))
                    .currency("EUR")
                    .status(AccountStatus.ACTIVE)
                    .build();

            // Then
            assertThat(builtAccount).isNotNull();
            assertThat(builtAccount.getAccountNumber()).isEqualTo("ACC-002");
            assertThat(builtAccount.getOwnerId()).isEqualTo("user-456");
            assertThat(builtAccount.getBalance()).isEqualTo(BigDecimal.valueOf(500));
            assertThat(builtAccount.getCurrency()).isEqualTo("EUR");
        }
    }

    @Nested
    @DisplayName("Account Operations")
    class AccountOperations {

        @Test
        @DisplayName("Should deposit money")
        void shouldDepositMoney() {
            // Given
            BigDecimal depositAmount = BigDecimal.valueOf(200);
            BigDecimal initialBalance = account.getBalance();

            // When
            account.setBalance(account.getBalance().add(depositAmount));

            // Then
            assertThat(account.getBalance()).isEqualTo(initialBalance.add(depositAmount));
        }

        @Test
        @DisplayName("Should withdraw money")
        void shouldWithdrawMoney() {
            // Given
            BigDecimal withdrawAmount = BigDecimal.valueOf(300);
            BigDecimal initialBalance = account.getBalance();

            // When
            account.setBalance(account.getBalance().subtract(withdrawAmount));

            // Then
            assertThat(account.getBalance()).isEqualTo(initialBalance.subtract(withdrawAmount));
        }

        @Test
        @DisplayName("Should check if account has sufficient funds")
        void shouldCheckIfAccountHasSufficientFunds() {
            // Given & When & Then
            assertThat(account.getBalance().compareTo(BigDecimal.valueOf(500))).isGreaterThanOrEqualTo(0);
            assertThat(account.getBalance().compareTo(BigDecimal.valueOf(2000))).isLessThan(0);
        }

        @Test
        @DisplayName("Should freeze account")
        void shouldFreezeAccount() {
            // Given & When
            account.setStatus(AccountStatus.FROZEN);

            // Then
            assertThat(account.getStatus()).isEqualTo(AccountStatus.FROZEN);
        }

        @Test
        @DisplayName("Should close account")
        void shouldCloseAccount() {
            // Given & When
            account.setStatus(AccountStatus.CLOSED);

            // Then
            assertThat(account.getStatus()).isEqualTo(AccountStatus.CLOSED);
        }
    }

    @Nested
    @DisplayName("Account Validation")
    class AccountValidation {

        @Test
        @DisplayName("Should validate account number format")
        void shouldValidateAccountNumberFormat() {
            // Given & When & Then
            assertThat(account.getAccountNumber()).matches("^ACC-\\d{3}$");
        }

        @Test
        @DisplayName("Should validate account has owner")
        void shouldValidateAccountHasOwner() {
            // Given & When & Then
            assertThat(account.getOwnerId()).isNotBlank();
        }

        @Test
        @DisplayName("Should validate account has currency")
        void shouldValidateAccountHasCurrency() {
            // Given & When & Then
            assertThat(account.getCurrency()).isNotBlank();
            assertThat(account.getCurrency()).hasSize(3);
        }
    }
}
