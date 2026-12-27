package com.gautam.bank.dto;

import com.gautam.bank.model.AccountType;

import jakarta.validation.constraints.NotNull;

public class AccountRequest {
    @NotNull(message = "Customer ID is required")
    private long customerId;

    @NotNull(message = "Account type is required")
    private AccountType accountType;

    public Long getCustomerId(){
        return customerId;
    }

    public void setCustomerId(Long customerId){
        this.customerId = customerId;
    }

    public AccountType getAccountType(){
        return accountType;
    }

    public void setAccountType(AccountType accountType){
        this.accountType = accountType;
    }

}
