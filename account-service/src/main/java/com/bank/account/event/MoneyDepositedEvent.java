package com.bank.account.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MoneyDepositedEvent {

    private UUID accountId;
    private BigDecimal amount;
    private String description;
    private BigDecimal newBalance;
    private LocalDateTime occurredAt;
}
