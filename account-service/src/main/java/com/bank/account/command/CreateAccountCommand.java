package com.bank.account.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateAccountCommand {

    private UUID accountId;
    private String accountNumber;
    private String ownerId;
    private BigDecimal initialBalance;
}
