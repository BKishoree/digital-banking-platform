package com.bank.account.resolver;

import com.bank.account.dto.CreateAccountRequest;
import com.bank.account.dto.DepositRequest;
import com.bank.account.dto.WithdrawRequest;
import com.bank.account.model.Account;
import com.bank.account.model.Transaction;
import com.bank.account.service.AccountService;
import graphql.kickstart.tools.GraphQLMutationResolver;
import graphql.kickstart.tools.GraphQLQueryResolver;
import graphql.kickstart.tools.GraphQLSubscriptionResolver;
import lombok.RequiredArgsConstructor;
import org.reactivestreams.Publisher;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class AccountResolver implements GraphQLQueryResolver, GraphQLMutationResolver, GraphQLSubscriptionResolver {

    private final AccountService accountService;

    // Queries
    public Account getAccount(UUID id) {
        return accountService.getAccount(id);
    }

    public List<Account> getAccountsByOwner(String ownerId) {
        return accountService.getAccountsByOwner(ownerId);
    }

    // Mutations
    public Account createAccount(String accountNumber, String ownerId, BigDecimal initialBalance) {
        CreateAccountRequest request = CreateAccountRequest.builder()
                .accountNumber(accountNumber)
                .ownerId(ownerId)
                .initialBalance(initialBalance)
                .build();
        return accountService.createAccount(request);
    }

    public Account deposit(UUID accountId, BigDecimal amount, String description) {
        return accountService.deposit(accountId, amount, description);
    }

    public Account withdraw(UUID accountId, BigDecimal amount) {
        return accountService.withdraw(accountId, amount);
    }

    public void freezeAccount(UUID accountId) {
        accountService.freezeAccount(accountId);
    }

    public void closeAccount(UUID accountId) {
        accountService.closeAccount(accountId);
    }

    // Subscriptions
    public Publisher<Account> balanceUpdates(UUID accountId) {
        return Flux.interval(Duration.ofSeconds(5))
                .map tick -> accountService.getAccount(accountId))
                .distinctUntilChanged(Account::getBalance);
    }

    public Publisher<Transaction> transactionNotifications(String ownerId) {
        return Flux.interval(Duration.ofSeconds(10))
                .flatMap(tick -> Flux.fromIterable(
                        accountService.getAccountsByOwner(ownerId))
                        .flatMap(account -> Flux.fromIterable(
                                accountService.getTransactionHistory(account.getId()))))
                .distinct(Transaction::getId);
    }
}
