package com.gautam.bank.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gautam.bank.dto.OwnAccountResponse;
import com.gautam.bank.dto.OwnTransactionResponse;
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

    public CustomerPortalService(
            AppUserRepository appUserRepository,
            AccountRepository accountRepository,
            TransactionRepository transactionRepository) {

        this.appUserRepository = appUserRepository;
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    public List<OwnAccountResponse> getOwnAccounts(String username) {

        return accountRepository.findByCustomer_Id(findCustomerId(username))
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

    // Someone else's account gives the same 404 as a missing one,
    // so a customer can't discover which account IDs exist.
    private Account findOwnAccount(String username, Long accountId) {

        return accountRepository
                .findByIdAndCustomer_Id(accountId, findCustomerId(username))
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Account not found with ID: " + accountId));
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
