package com.bank.account.service;

import com.bank.account.command.CreateAccountCommand;
import com.bank.account.command.DepositMoneyCommand;
import com.bank.account.command.WithdrawMoneyCommand;
import com.bank.account.dto.CreateAccountRequest;
import com.bank.account.model.Account;
import com.bank.account.model.AccountStatus;
import com.bank.account.model.Transaction;
import com.bank.account.model.TransactionStatus;
import com.bank.account.model.TransactionType;
import com.bank.account.repository.AccountRepository;
import com.bank.account.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final CommandGateway commandGateway;

    @Transactional
    public Account createAccount(CreateAccountRequest request) {
        if (accountRepository.existsByAccountNumber(request.getAccountNumber())) {
            throw new IllegalArgumentException("Account number already exists");
        }

        UUID accountId = UUID.randomUUID();

        commandGateway.send(CreateAccountCommand.builder()
                .accountId(accountId)
                .accountNumber(request.getAccountNumber())
                .ownerId(request.getOwnerId())
                .initialBalance(request.getInitialBalance())
                .build());

        Account account = Account.builder()
                .id(accountId)
                .accountNumber(request.getAccountNumber())
                .ownerId(request.getOwnerId())
                .balance(request.getInitialBalance())
                .currency("USD")
                .status(AccountStatus.ACTIVE)
                .build();

        return accountRepository.save(account);
    }

    @Transactional(readOnly = true)
    public Account getAccount(UUID id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found: " + id));
    }

    @Transactional(readOnly = true)
    public List<Account> getAccountsByOwner(String ownerId) {
        return accountRepository.findByOwnerId(ownerId);
    }

    @Transactional
    public Account deposit(UUID accountId, BigDecimal amount, String description) {
        Account account = getAccount(accountId);

        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new IllegalStateException("Account is not active");
        }

        commandGateway.send(DepositMoneyCommand.builder()
                .accountId(accountId)
                .amount(amount)
                .description(description)
                .build());

        account.setBalance(account.getBalance().add(amount));
        return accountRepository.save(account);
    }

    @Transactional
    public Account withdraw(UUID accountId, BigDecimal amount) {
        Account account = getAccount(accountId);

        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new IllegalStateException("Account is not active");
        }

        if (account.getBalance().compareTo(amount) < 0) {
            throw new IllegalStateException("Insufficient funds");
        }

        commandGateway.send(WithdrawMoneyCommand.builder()
                .accountId(accountId)
                .amount(amount)
                .build());

        account.setBalance(account.getBalance().subtract(amount));
        return accountRepository.save(account);
    }

    @Transactional
    public void freezeAccount(UUID accountId) {
        Account account = getAccount(accountId);
        account.setStatus(AccountStatus.FROZEN);
        accountRepository.save(account);
    }

    @Transactional
    public void closeAccount(UUID accountId) {
        Account account = getAccount(accountId);

        if (account.getBalance().compareTo(BigDecimal.ZERO) > 0) {
            throw new IllegalStateException("Cannot close account with balance");
        }

        account.setStatus(AccountStatus.CLOSED);
        accountRepository.save(account);
    }

    @Transactional(readOnly = true)
    public List<Transaction> getTransactionHistory(UUID accountId) {
        return transactionRepository.findByAccountIdOrderByCreatedAtDesc(accountId);
    }
}
