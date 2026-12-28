package com.gautam.bank.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "transactions")
public class Transaction {
    

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType transactionType;

    @NotNull
    @DecimalMin(value = "0.01")
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @ManyToOne
    @JoinColumn(name = "source_account_id")
    private Account sourceAccount;

    @ManyToOne
    @JoinColumn(name = "destination_account_id")
    private Account destinationAccount;

    protected Transaction() {}

    public Transaction(
        TransactionType transactionType, BigDecimal amount, Account sourceAccount, Account destinationAccount, BigDecimal sourceBalanceAfter, BigDecimal destinationBalanceAfter){

            this.transactionType = transactionType;
            this.amount = amount;
            this.sourceAccount = sourceAccount;
            this.destinationAccount = destinationAccount;
            this.sourceBalanceAfter = sourceBalanceAfter;
            this.destinationBalanceAfter = destinationBalanceAfter;
            this.createdAt = LocalDateTime.now();

        }

        public Long getId(){
            return id;
        }
        public TransactionType getTransactionType() {
            return transactionType;
        }

        public BigDecimal getAmount() {
            return amount;
        }

        public LocalDateTime getCreatedAt() {
            return createdAt;
        }

        public Account getSourceAccount() {
            return sourceAccount;
        }

        public Account getDestinationAccount() {
            return destinationAccount;
        }

        @Column(precision = 19, scale = 2)
        private BigDecimal sourceBalanceAfter;

        @Column(precision = 19, scale = 2)
        private BigDecimal destinationBalanceAfter;

        public BigDecimal getSourceBalanceAfter() {
             return sourceBalanceAfter;
        }

        public BigDecimal getDestinationBalanceAfter() {
             return destinationBalanceAfter;
        }

}