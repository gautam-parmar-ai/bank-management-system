package com.gautam.bank.dto;

import java.math.BigDecimal;
import java.util.List;
import com.gautam.bank.dto.TransactionResponse;

public class AccountStatementResponse {
    
    private String accountNumber;
    private String accountType;
    private String accountHolderName;
    private BigDecimal currentBalance;
    private List<TransactionResponse> transactions;

    public AccountStatementResponse(
        String accountNumber,
        String accountType,
        String accountHolderName,
        BigDecimal currentBalance,
        List<TransactionResponse> transactions
    ) {
        this.accountNumber = accountNumber;
        this.accountType = accountType;
        this.accountHolderName = accountHolderName;
        this.currentBalance = currentBalance;
        this.transactions = transactions;
    }

    public String getAccountNumber() {
        return accountNumber;
    }


    public String getAccountType() {
        return accountType;
    }


    public String getAccountHolderName() {
        return accountHolderName;
    }


    public BigDecimal getCurrentBalance() {
        return currentBalance;
    }


    public List<TransactionResponse> getTransactions() {
        return transactions;
    }


}
