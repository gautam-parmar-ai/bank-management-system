package com.gautam.bank.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.gautam.bank.model.Account;
import com.gautam.bank.model.AccountStatus;
import com.gautam.bank.model.AccountType;

public record OwnAccountResponse(
        Long id,
        String accountNumber,
        AccountType accountType,
        BigDecimal balance,
        AccountStatus status,
        LocalDateTime createdAt) {

    public static OwnAccountResponse from(Account account) {
        return new OwnAccountResponse(
                account.getId(),
                account.getAccountNumber(),
                account.getAccountType(),
                account.getBalance(),
                account.getStatus(),
                account.getCreatedAt()
        );
    }
}
