package com.gautam.bank.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gautam.bank.dto.OwnAccountResponse;
import com.gautam.bank.dto.OwnTransactionResponse;
import com.gautam.bank.dto.TransactionResponse;
import com.gautam.bank.exception.ResourceNotFoundException;
import com.gautam.bank.model.Account;
import com.gautam.bank.model.AppUser;
import com.gautam.bank.repository.AccountRepository;
import com.gautam.bank.repository.AppUserRepository;
import com.gautam.bank.repository.TransactionRepository;

/**
 * Data for logged-in customers. Every method starts from the username in the
 * verified token, never from a customer ID supplied by the client.
 */
@Service
@Transactional(readOnly = true)
public class CustomerPortalService {

    private final AppUserRepository appUserRepository;
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final TransactionService transactionService;

    public CustomerPortalService(
            AppUserRepository appUserRepository,
            AccountRepository accountRepository,
            TransactionRepository transactionRepository,
            TransactionService transactionService) {

        this.appUserRepository = appUserRepository;
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.transactionService = transactionService;
    }

    public List<OwnAccountResponse> getOwnAccounts(String username) {

        return accountRepository.findByCustomer_IdOrderById(findCustomerId(username))
                .stream()
                .map(OwnAccountResponse::from)
                .toList();
    }

    public OwnAccountResponse getOwnAccount(String username, Long accountId) {
        return OwnAccountResponse.from(findOwnAccount(username, accountId));
    }

    public Page<OwnTransactionResponse> getOwnTransactions(
            String username, Long accountId, Pageable pageable) {

        Account account = findOwnAccount(username, accountId);

        return transactionRepository
                .findBySourceAccount_IdOrDestinationAccount_IdOrderByCreatedAtDesc(
                        account.getId(), account.getId(), pageable)
                .map(transaction ->
                        OwnTransactionResponse.from(transaction, account.getId()));
    }

    @Transactional
    public OwnTransactionResponse transfer(
            String username,
            Long sourceAccountId,
            String destinationAccountNumber,
            BigDecimal amount) {

        // Check ownership and find the destination without loading either account,
        // so TransactionService reads fresh balances after locking them.
        if (!accountRepository.existsByIdAndCustomer_Id(
                sourceAccountId, findCustomerId(username))) {

            throw accountNotFound(sourceAccountId);
        }

        Long destinationAccountId = accountRepository
                .findIdByAccountNumber(destinationAccountNumber)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No account exists with the number: " + destinationAccountNumber));

        TransactionResponse transaction = transactionService.transfer(
                sourceAccountId, destinationAccountId, amount);

        // Leaves out the destination's balance, which belongs to someone else.
        return new OwnTransactionResponse(
                transaction.getTransactionId(),
                transaction.getTransactionType(),
                transaction.getAmount(),
                transaction.getSourceAccountNumber(),
                transaction.getDestinationAccountNumber(),
                transaction.getSourceBalanceAfter(),
                transaction.getCreatedAt());
    }

    // Someone else's account gives the same 404 as a missing one,
    // so a customer can't discover which account IDs exist.
    private Account findOwnAccount(String username, Long accountId) {

        return accountRepository
                .findByIdAndCustomer_Id(accountId, findCustomerId(username))
                .orElseThrow(() -> accountNotFound(accountId));
    }

    private ResourceNotFoundException accountNotFound(Long accountId) {
        return new ResourceNotFoundException("Account not found with ID: " + accountId);
    }

    private Long findCustomerId(String username) {

        AppUser appUser = appUserRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (appUser.getCustomer() == null) {
            throw new ResourceNotFoundException(
                    "This login is not linked to a customer profile yet");
        }

        return appUser.getCustomer().getId();
    }
}
