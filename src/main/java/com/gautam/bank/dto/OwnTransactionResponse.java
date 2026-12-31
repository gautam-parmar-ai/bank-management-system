package com.gautam.bank.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.gautam.bank.model.Account;
import com.gautam.bank.model.Transaction;
import com.gautam.bank.model.TransactionType;

/**
 * A transaction as one account's owner may see it.
 * Unlike TransactionResponse, it never contains the other account's balance.
 */
public record OwnTransactionResponse(
        Long transactionId,
        TransactionType transactionType,
        BigDecimal amount,
        String sourceAccountNumber,
        String destinationAccountNumber,
        BigDecimal balanceAfter,
        LocalDateTime createdAt) {

    public static OwnTransactionResponse from(Transaction transaction, Long ownAccountId) {

        Account source = transaction.getSourceAccount();
        Account destination = transaction.getDestinationAccount();

        boolean moneyLeftOwnAccount =
                source != null && source.getId().equals(ownAccountId);

        return new OwnTransactionResponse(
                transaction.getId(),
                transaction.getTransactionType(),
                transaction.getAmount(),
                source != null ? source.getAccountNumber() : null,
                destination != null ? destination.getAccountNumber() : null,
                moneyLeftOwnAccount
                        ? transaction.getSourceBalanceAfter()
                        : transaction.getDestinationBalanceAfter(),
                transaction.getCreatedAt()
        );
    }
}
