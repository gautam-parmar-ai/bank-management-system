package com.gautam.bank.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.gautam.bank.model.TransactionType;

public class TransactionResponse {

    private Long transactionId;
    private TransactionType transactionType;
    private BigDecimal amount;

    private String sourceAccountNumber;
    private String destinationAccountNumber;

    private BigDecimal sourceBalanceAfter;
    private BigDecimal destinationBalanceAfter;

    private LocalDateTime createdAt;

    public TransactionResponse(
            Long transactionId,
            TransactionType transactionType,
            BigDecimal amount,
            String sourceAccountNumber,
            String destinationAccountNumber,
            BigDecimal sourceBalanceAfter,
            BigDecimal destinationBalanceAfter,
            LocalDateTime createdAt) {

        this.transactionId = transactionId;
        this.transactionType = transactionType;
        this.amount = amount;
        this.sourceAccountNumber = sourceAccountNumber;
        this.destinationAccountNumber = destinationAccountNumber;
        this.sourceBalanceAfter = sourceBalanceAfter;
        this.destinationBalanceAfter = destinationBalanceAfter;
        this.createdAt = createdAt;
    }

    public Long getTransactionId() {
        return transactionId;
    }

    public TransactionType getTransactionType() {
        return transactionType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getSourceAccountNumber() {
        return sourceAccountNumber;
    }

    public String getDestinationAccountNumber() {
        return destinationAccountNumber;
    }

    public BigDecimal getSourceBalanceAfter() {
        return sourceBalanceAfter;
    }

    public BigDecimal getDestinationBalanceAfter() {
        return destinationBalanceAfter;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}