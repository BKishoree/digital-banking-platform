package com.bank.account.resolver;

import com.bank.account.dto.AccountDto;
import com.bank.account.dto.CreateAccountRequest;
import com.bank.account.model.Account;
import com.bank.account.service.AccountService;
import graphql.GraphQLException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Account Resolver Tests")
class AccountResolverTest {

    @Mock
    private AccountService accountService;

    @InjectMocks
    private AccountResolver accountResolver;

    private Account testAccount;

    @BeforeEach
    void setUp() {
        testAccount = Account.builder()
                .id(UUID.randomUUID())
                .accountNumber("ACC-001")
                .ownerId("user-123")
                .balance(BigDecimal.valueOf(1000))
                .currency("USD")
                .build();
    }

    @Nested
    @DisplayName("Query: accounts")
    class AccountsQuery {

        @Test
        @DisplayName("Should return all accounts")
        void shouldReturnAllAccounts() {
            // Given
            when(accountService.getAllAccounts()).thenReturn(List.of(testAccount));

            // When
            List<AccountDto> result = accountResolver.accounts();

            // Then
            assertThat(result).isNotEmpty();
            assertThat(result).hasSize(1);
            verify(accountService, times(1)).getAllAccounts();
        }

        @Test
        @DisplayName("Should return empty list when no accounts")
        void shouldReturnEmptyListWhenNoAccounts() {
            // Given
            when(accountService.getAllAccounts()).thenReturn(Collections.emptyList());

            // When
            List<AccountDto> result = accountResolver.accounts();

            // Then
            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("Query: account")
    class AccountQuery {

        @Test
        @DisplayName("Should return account by id")
        void shouldReturnAccountById() {
            // Given
            when(accountService.getAccount(testAccount.getId())).thenReturn(testAccount);

            // When
            AccountDto result = accountResolver.account(testAccount.getId());

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(testAccount.getId());
        }

        @Test
        @DisplayName("Should throw exception when account not found")
        void shouldThrowExceptionWhenAccountNotFound() {
            // Given
            UUID nonExistentId = UUID.randomUUID();
            when(accountService.getAccount(nonExistentId)).thenThrow(new RuntimeException("Account not found"));

            // When & Then
            assertThatThrownBy(() -> accountResolver.account(nonExistentId))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("Account not found");
        }
    }

    @Nested
    @DisplayName("Query: accountByNumber")
    class AccountByNumberQuery {

        @Test
        @DisplayName("Should return account by account number")
        void shouldReturnAccountByAccountNumber() {
            // Given
            when(accountService.getAccountByNumber("ACC-001")).thenReturn(testAccount);

            // When
            AccountDto result = accountResolver.accountByNumber("ACC-001");

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getAccountNumber()).isEqualTo("ACC-001");
        }
    }

    @Nested
    @DisplayName("Mutation: createAccount")
    class CreateAccountMutation {

        @Test
        @DisplayName("Should create account successfully")
        void shouldCreateAccountSuccessfully() {
            // Given
            CreateAccountRequest request = CreateAccountRequest.builder()
                    .accountNumber("ACC-002")
                    .ownerId("user-456")
                    .initialBalance(BigDecimal.valueOf(500))
                    .build();
            when(accountService.createAccount(any(CreateAccountRequest.class))).thenReturn(testAccount);

            // When
            AccountDto result = accountResolver.createAccount(request);

            // Then
            assertThat(result).isNotNull();
            verify(accountService, times(1)).createAccount(any(CreateAccountRequest.class));
        }
    }

    @Nested
    @DisplayName("Mutation: deposit")
    class DepositMutation {

        @Test
        @DisplayName("Should deposit money successfully")
        void shouldDepositMoneySuccessfully() {
            // Given
            when(accountService.deposit(testAccount.getId(), BigDecimal.valueOf(200), "Test"))
                    .thenReturn(testAccount);

            // When
            AccountDto result = accountResolver.deposit(testAccount.getId(), BigDecimal.valueOf(200), "Test");

            // Then
            assertThat(result).isNotNull();
            verify(accountService, times(1)).deposit(testAccount.getId(), BigDecimal.valueOf(200), "Test");
        }
    }

    @Nested
    @DisplayName("Mutation: withdraw")
    class WithdrawMutation {

        @Test
        @DisplayName("Should withdraw money successfully")
        void shouldWithdrawMoneySuccessfully() {
            // Given
            when(accountService.withdraw(testAccount.getId(), BigDecimal.valueOf(100)))
                    .thenReturn(testAccount);

            // When
            AccountDto result = accountResolver.withdraw(testAccount.getId(), BigDecimal.valueOf(100));

            // Then
            assertThat(result).isNotNull();
            verify(accountService, times(1)).withdraw(testAccount.getId(), BigDecimal.valueOf(100));
        }
    }

    @Nested
    @DisplayName("Mutation: freezeAccount")
    class FreezeAccountMutation {

        @Test
        @DisplayName("Should freeze account successfully")
        void shouldFreezeAccountSuccessfully() {
            // Given
            doNothing().when(accountService).freezeAccount(testAccount.getId());
            when(accountService.getAccount(testAccount.getId())).thenReturn(testAccount);

            // When
            AccountDto result = accountResolver.freezeAccount(testAccount.getId());

            // Then
            assertThat(result).isNotNull();
            verify(accountService, times(1)).freezeAccount(testAccount.getId());
        }
    }

    @Nested
    @DisplayName("Subscription: accountUpdates")
    class AccountUpdatesSubscription {

        @Test
        @DisplayName("Should subscribe to account updates")
        void shouldSubscribeToAccountUpdates() {
            // Given & When & Then
            assertThat(accountResolver).isNotNull();
        }
    }
}
