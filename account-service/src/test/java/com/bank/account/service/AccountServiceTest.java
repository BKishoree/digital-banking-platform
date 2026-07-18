package com.bank.account.service;

import com.bank.account.model.Account;
import com.bank.account.model.AccountStatus;
import com.bank.account.repository.AccountRepository;
import com.bank.account.dto.CreateAccountRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Account Service Tests")
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private AccountService accountService;

    private Account testAccount;

    @BeforeEach
    void setUp() {
        testAccount = Account.builder()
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
        @DisplayName("Should create account successfully")
        void shouldCreateAccountSuccessfully() {
            // Given
            CreateAccountRequest request = CreateAccountRequest.builder()
                    .accountNumber("ACC-002")
                    .ownerId("user-456")
                    .initialBalance(BigDecimal.valueOf(500))
                    .build();

            when(accountRepository.existsByAccountNumber("ACC-002")).thenReturn(false);
            when(accountRepository.save(any(Account.class))).thenReturn(testAccount);

            // When
            Account result = accountService.createAccount(request);

            // Then
            assertThat(result).isNotNull();
            verify(accountRepository, times(1)).save(any(Account.class));
        }

        @Test
        @DisplayName("Should throw exception when account number exists")
        void shouldThrowExceptionWhenAccountNumberExists() {
            // Given
            CreateAccountRequest request = CreateAccountRequest.builder()
                    .accountNumber("ACC-001")
                    .ownerId("user-456")
                    .initialBalance(BigDecimal.valueOf(500))
                    .build();

            when(accountRepository.existsByAccountNumber("ACC-001")).thenReturn(true);

            // When & Then
            assertThatThrownBy(() -> accountService.createAccount(request))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Account number already exists");
        }
    }

    @Nested
    @DisplayName("Get Account")
    class GetAccount {

        @Test
        @DisplayName("Should get account by id")
        void shouldGetAccountById() {
            // Given
            when(accountRepository.findById(testAccount.getId())).thenReturn(Optional.of(testAccount));

            // When
            Account result = accountService.getAccount(testAccount.getId());

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(testAccount.getId());
        }

        @Test
        @DisplayName("Should throw exception when account not found")
        void shouldThrowExceptionWhenAccountNotFound() {
            // Given
            UUID nonExistentId = UUID.randomUUID();
            when(accountRepository.findById(nonExistentId)).thenReturn(Optional.empty());

            // When & Then
            assertThatThrownBy(() -> accountService.getAccount(nonExistentId))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("Account not found");
        }
    }

    @Nested
    @DisplayName("Deposit")
    class Deposit {

        @Test
        @DisplayName("Should deposit money successfully")
        void shouldDepositMoneySuccessfully() {
            // Given
            when(accountRepository.findById(testAccount.getId())).thenReturn(Optional.of(testAccount));
            when(accountRepository.save(any(Account.class))).thenReturn(testAccount);

            // When
            Account result = accountService.deposit(testAccount.getId(), BigDecimal.valueOf(500), "Test");

            // Then
            assertThat(result).isNotNull();
            verify(accountRepository, times(1)).save(any(Account.class));
        }

        @Test
        @DisplayName("Should throw exception when depositing to inactive account")
        void shouldThrowExceptionWhenDepositingToInactiveAccount() {
            // Given
            Account inactiveAccount = Account.builder()
                    .id(UUID.randomUUID())
                    .status(AccountStatus.INACTIVE)
                    .build();
            when(accountRepository.findById(inactiveAccount.getId())).thenReturn(Optional.of(inactiveAccount));

            // When & Then
            assertThatThrownBy(() -> accountService.deposit(inactiveAccount.getId(), BigDecimal.valueOf(100), "Test"))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("Account is not active");
        }
    }

    @Nested
    @DisplayName("Withdraw")
    class Withdraw {

        @Test
        @DisplayName("Should withdraw money successfully")
        void shouldWithdrawMoneySuccessfully() {
            // Given
            when(accountRepository.findById(testAccount.getId())).thenReturn(Optional.of(testAccount));
            when(accountRepository.save(any(Account.class))).thenReturn(testAccount);

            // When
            Account result = accountService.withdraw(testAccount.getId(), BigDecimal.valueOf(200));

            // Then
            assertThat(result).isNotNull();
            verify(accountRepository, times(1)).save(any(Account.class));
        }

        @Test
        @DisplayName("Should throw exception when insufficient funds")
        void shouldThrowExceptionWhenInsufficientFunds() {
            // Given
            Account lowBalanceAccount = Account.builder()
                    .id(UUID.randomUUID())
                    .balance(BigDecimal.valueOf(50))
                    .status(AccountStatus.ACTIVE)
                    .build();
            when(accountRepository.findById(lowBalanceAccount.getId())).thenReturn(Optional.of(lowBalanceAccount));

            // When & Then
            assertThatThrownBy(() -> accountService.withdraw(lowBalanceAccount.getId(), BigDecimal.valueOf(100)))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("Insufficient funds");
        }
    }

    @Nested
    @DisplayName("Freeze Account")
    class FreezeAccount {

        @Test
        @DisplayName("Should freeze account successfully")
        void shouldFreezeAccountSuccessfully() {
            // Given
            when(accountRepository.findById(testAccount.getId())).thenReturn(Optional.of(testAccount));
            when(accountRepository.save(any(Account.class))).thenReturn(testAccount);

            // When
            accountService.freezeAccount(testAccount.getId());

            // Then
            verify(accountRepository, times(1)).save(any(Account.class));
        }
    }
}
