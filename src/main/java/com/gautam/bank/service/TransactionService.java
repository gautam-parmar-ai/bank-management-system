package com.gautam.bank.service;

import java.math.BigDecimal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.stereotype.Service;

import com.gautam.bank.dto.AccountStatementResponse;
import com.gautam.bank.dto.TransactionResponse;
import com.gautam.bank.exception.BusinessRuleException;
import com.gautam.bank.exception.ResourceNotFoundException;
import com.gautam.bank.model.Account;
import com.gautam.bank.model.AccountStatus;
import com.gautam.bank.model.Transaction;
import com.gautam.bank.model.TransactionType;
import com.gautam.bank.repository.AccountRepository;
import com.gautam.bank.repository.TransactionRepository;


import jakarta.transaction.Transactional;

@Service
public class TransactionService {
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final AuditService auditService;

    public TransactionService(
            AccountRepository accountRepository,
            TransactionRepository transactionRepository,
            AuditService auditService){

        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.auditService = auditService;

    }

    @Transactional
    public TransactionResponse deposit(Long accountId, BigDecimal amount)
    {

        Account account = lockAccount(accountId, "Account");

        if(account.getStatus() != AccountStatus.ACTIVE){
            throw new BusinessRuleException("Cannot deposit into an inactive account");

        }

        if(amount == null || amount.compareTo(BigDecimal.ZERO) <= 0){
            throw new BusinessRuleException("Deposit amount must be greater than zero");
        }

        account.deposit(amount);
        auditService.logAction("DEPOSIT", "Deposited " + amount + " into account " + account.getAccountNumber());

        Transaction transaction = new Transaction(TransactionType.DEPOSIT, amount, null, account, null, account.getBalance());
        return mapToResponse(transactionRepository.save(transaction));
    }

    @Transactional
    public TransactionResponse withdraw(Long accountId, BigDecimal amount)
    {
        Account account = lockAccount(accountId, "Account");

        if(account.getStatus() != AccountStatus.ACTIVE){
            throw new BusinessRuleException("Cannot withdraw from inactive account");
        }

        if(amount == null || amount.compareTo(BigDecimal.ZERO) <= 0){
            throw new BusinessRuleException("Withdrawal amount must be greater than zero");
        }

        if (amount.compareTo(account.getBalance()) > 0) {
            throw new BusinessRuleException("Insufficient account balance");
        }

        account.withdrawal(amount);
        auditService.logAction("WITHDRAWAL", "Withdrew " + amount + " from account " + account.getAccountNumber());

        Transaction transaction = new Transaction(TransactionType.WITHDRAWAL, amount, account, null, account.getBalance(), null);

        return mapToResponse(transactionRepository.save(transaction));
    }


    @Transactional
    public TransactionResponse transfer(Long sourceAccountId, Long destinationAccountId, BigDecimal amount){

        Account sourceAccount;
        Account destinationAccount;

        // Always lock the lower ID first. Otherwise two opposite transfers could each
        // hold one account while waiting for the other (a deadlock).
        if(sourceAccountId < destinationAccountId){
            sourceAccount = lockAccount(sourceAccountId, "Source account");
            destinationAccount = lockAccount(destinationAccountId, "Destination account");
        } else {
            destinationAccount = lockAccount(destinationAccountId, "Destination account");
            sourceAccount = lockAccount(sourceAccountId, "Source account");
        }

        if(sourceAccountId.equals(destinationAccountId)){
            throw new BusinessRuleException("Source and destination accounts cannot be the same");
        }

        if(sourceAccount.getStatus() != AccountStatus.ACTIVE || destinationAccount.getStatus() != AccountStatus.ACTIVE){
            throw new BusinessRuleException("Both accounts must be active");
        } 

        if(amount == null || amount.compareTo(BigDecimal.ZERO) <= 0){
            throw new BusinessRuleException("Transfer amount must be greater than zero");
        }

        if(amount.compareTo(sourceAccount.getBalance()) > 0){
            throw new BusinessRuleException("Insufficient account balance");
        }

        sourceAccount.withdrawal(amount);
        destinationAccount.deposit(amount);
        auditService.logAction("TRANSFER", "Transferred " + amount + " from account "
            + sourceAccount.getAccountNumber() + " to account " + destinationAccount.getAccountNumber());

        Transaction transaction = new Transaction(TransactionType.TRANSFER, amount, sourceAccount, destinationAccount, sourceAccount.getBalance(), destinationAccount.getBalance());

        return mapToResponse(transactionRepository.save(transaction));
    }

    private Account lockAccount(Long accountId, String label) {
        return accountRepository.findByIdForUpdate(accountId)
            .orElseThrow(() -> new ResourceNotFoundException(label + " not found with ID: " + accountId));
    }

    public Page<TransactionResponse> getAccountTransactions(Long accountId, Pageable pageable) {

    accountRepository.findById(accountId)
        .orElseThrow(() -> new ResourceNotFoundException(
            "Account not found with ID: " + accountId
        ));

            return transactionRepository
            .findBySourceAccount_IdOrDestinationAccount_IdOrderByCreatedAtDesc(
                accountId, accountId, pageable
            )
            .map(this::mapToResponse);
    }

    private TransactionResponse mapToResponse(Transaction transaction) {

        return new TransactionResponse(
            transaction.getId(),
            transaction.getTransactionType(),
            transaction.getAmount(),
            
            transaction.getSourceAccount() != null ? transaction.getSourceAccount().getAccountNumber() : null,

            transaction.getDestinationAccount() != null ? transaction.getDestinationAccount().getAccountNumber() : null,

            transaction.getSourceBalanceAfter(),
            transaction.getDestinationBalanceAfter(),
            transaction.getCreatedAt()
        );
    }

    public AccountStatementResponse getAccountStatement(
        Long accountId, Pageable pageable
    ) {
        Account account = accountRepository.findById(accountId)
        .orElseThrow( () -> new ResourceNotFoundException("Account not found with ID: " + accountId));

        Page<TransactionResponse> transactions = getAccountTransactions(accountId, pageable);

        String accountHolderName = account.getCustomer().getFirstName() + " " + account.getCustomer().getLastName();

        return new AccountStatementResponse(account.getAccountNumber(), account.getAccountType().name(), accountHolderName, account.getBalance(), transactions.getContent() );
    }

}
