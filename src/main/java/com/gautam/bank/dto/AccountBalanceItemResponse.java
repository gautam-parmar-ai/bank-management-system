
package com.gautam.bank.dto;

import java.math.BigDecimal;

import com.gautam.bank.model.AccountStatus;
import com.gautam.bank.model.AccountType;

public class AccountBalanceItemResponse {

    private Long accountId;
    private String accountNumber;
    private AccountType accountType;
    private BigDecimal balance;
    private AccountStatus status;

    public AccountBalanceItemResponse(
            Long accountId,
            String accountNumber,
            AccountType accountType,
            BigDecimal balance,
            AccountStatus status) {

        this.accountId = accountId;
        this.accountNumber = accountNumber;
        this.accountType = accountType;
        this.balance = balance;
        this.status = status;
    }

    public Long getAccountId() {
        return accountId;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public AccountType getAccountType() {
        return accountType;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public AccountStatus getStatus() {
        return status;
    }
}
