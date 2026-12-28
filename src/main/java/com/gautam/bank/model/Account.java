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
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "accounts")
public class Account {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(unique = true, nullable = false)
    private String accountNumber;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccountType accountType;

    @NotNull
    @DecimalMin("0.00")
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balance;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccountStatus status;

    @NotNull
    @Column(nullable = false)
    private LocalDateTime createdAt;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    protected Account(){

    }
        public Account(String accountNumber, AccountType accountType, Customer customer){
            this.accountNumber = accountNumber;
            this.accountType = accountType;
            this.customer = customer;

            this.balance = BigDecimal.ZERO;
            this.status = AccountStatus.ACTIVE;
            this.createdAt = LocalDateTime.now();
        }


        public void setStatus(AccountStatus status){
            this.status = status;
        }



        //Getters Setters//



        public Long getId() {
            return id;
        }
        
        public String getAccountNumber() {
            return accountNumber;
        }
        
        public AccountType getAccountType() {
            return accountType;
        }
        public void setAccountType(AccountType accountType) {
            this.accountType = accountType;
        }
        public BigDecimal getBalance() {
            return balance;
        }
        
        public AccountStatus getStatus() {
            return status;
        }
        
        public LocalDateTime getCreatedAt() {
            return createdAt;
        }
        
        public Customer getCustomer() {
            return customer;
        }

        //Balance Update

        public void deposit(BigDecimal amount){
            this.balance = this.balance.add(amount);
        }

        public void withdrawal(BigDecimal amount){
            this.balance = this.balance.subtract(amount);
        }
        
    

}
