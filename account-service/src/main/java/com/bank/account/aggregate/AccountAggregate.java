package com.bank.account.aggregate;

import com.bank.account.command.CreateAccountCommand;
import com.bank.account.command.DepositMoneyCommand;
import com.bank.account.command.WithdrawMoneyCommand;
import com.bank.account.event.AccountCreatedEvent;
import com.bank.account.event.AccountFrozenEvent;
import com.bank.account.event.MoneyDepositedEvent;
import com.bank.account.event.MoneyWithdrawnEvent;
import com.bank.account.model.AccountStatus;
import lombok.Getter;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Aggregate
@Getter
public class AccountAggregate {

    @AggregateIdentifier
    private UUID accountId;
    private String accountNumber;
    private String ownerId;
    private BigDecimal balance;
    private AccountStatus status;
    private int version;

    protected AccountAggregate() {
    }

    @CommandHandler
    public AccountAggregate(CreateAccountCommand command) {
        if (command.getInitialBalance().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalStateException("Initial balance cannot be negative");
        }

        AggregateLifecycle.apply(AccountCreatedEvent.builder()
                .accountId(UUID.randomUUID())
                .accountNumber(command.getAccountNumber())
                .ownerId(command.getOwnerId())
                .initialBalance(command.getInitialBalance())
                .occurredAt(LocalDateTime.now())
                .build());
    }

    @CommandHandler
    public void handle(DepositMoneyCommand command) {
        if (status != AccountStatus.ACTIVE) {
            throw new IllegalStateException("Account is not active");
        }
        if (command.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalStateException("Deposit amount must be positive");
        }

        AggregateLifecycle.apply(MoneyDepositedEvent.builder()
                .accountId(command.getAccountId())
                .amount(command.getAmount())
                .description(command.getDescription())
                .newBalance(balance.add(command.getAmount()))
                .occurredAt(LocalDateTime.now())
                .build());
    }

    @CommandHandler
    public void handle(WithdrawMoneyCommand command) {
        if (status != AccountStatus.ACTIVE) {
            throw new IllegalStateException("Account is not active");
        }
        if (balance.compareTo(command.getAmount()) < 0) {
            throw new IllegalStateException("Insufficient funds");
        }

        AggregateLifecycle.apply(MoneyWithdrawnEvent.builder()
                .accountId(command.getAccountId())
                .amount(command.getAmount())
                .newBalance(balance.subtract(command.getAmount()))
                .occurredAt(LocalDateTime.now())
                .build());
    }

    @EventSourcingHandler
    public void on(AccountCreatedEvent event) {
        this.accountId = event.getAccountId();
        this.accountNumber = event.getAccountNumber();
        this.ownerId = event.getOwnerId();
        this.balance = event.getInitialBalance();
        this.status = AccountStatus.ACTIVE;
        this.version++;
    }

    @EventSourcingHandler
    public void on(MoneyDepositedEvent event) {
        this.balance = event.getNewBalance();
        this.version++;
    }

    @EventSourcingHandler
    public void on(MoneyWithdrawnEvent event) {
        this.balance = event.getNewBalance();
        this.version++;
    }

    @EventSourcingHandler
    public void on(AccountFrozenEvent event) {
        this.status = AccountStatus.FROZEN;
        this.version++;
    }
}
