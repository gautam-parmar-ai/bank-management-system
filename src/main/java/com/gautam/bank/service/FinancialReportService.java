
package com.gautam.bank.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.gautam.bank.dto.AccountBalanceItemResponse;
import com.gautam.bank.dto.CustomerAccountReportResponse;
import com.gautam.bank.dto.FinancialStatisticsResponse;
import com.gautam.bank.dto.TransactionResponse;
import com.gautam.bank.exception.ResourceNotFoundException;
import com.gautam.bank.model.Account;
import com.gautam.bank.model.Customer;
import com.gautam.bank.model.Transaction;
import com.gautam.bank.model.TransactionType;
import com.gautam.bank.repository.AccountRepository;
import com.gautam.bank.repository.CustomerRepository;
import com.gautam.bank.repository.TransactionRepository;
import com.gautam.bank.exception.BusinessRuleException;

@Service
public class FinancialReportService {

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;
    private final TransactionRepository transactionRepository;

    public FinancialReportService(
            AccountRepository accountRepository,
            CustomerRepository customerRepository,
            TransactionRepository transactionRepository) {

        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
        this.transactionRepository = transactionRepository;
    }

    // Validate date range

    private void validateDateRange(
        LocalDateTime startDate,
        LocalDateTime endDate) {

    if (startDate == null || endDate == null) {
        throw new BusinessRuleException(
                "Start date and end date are required"
        );
    }

    if (startDate.isAfter(endDate)) {
        throw new BusinessRuleException(
                "Start date cannot be after end date"
        );
    }
}

    // Transaction history report with date filtering and pagination

    public Page<TransactionResponse> getTransactionReport(
            LocalDateTime startDate,
            LocalDateTime endDate,
            Pageable pageable) {

        validateDateRange(startDate, endDate);

        return transactionRepository
                .findByCreatedAtBetweenOrderByCreatedAtDesc(
                        startDate,
                        endDate,
                        pageable
                )
                .map(this::mapToResponse);
    }

    // Customer account report

    public CustomerAccountReportResponse getCustomerAccountReport(
            Long customerId) {

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found with ID: " + customerId
                ));

        List<Account> accounts =
                accountRepository.findByCustomer_IdOrderById(customerId);

        BigDecimal totalBalance = BigDecimal.ZERO;

        for (Account account : accounts) {
            totalBalance = totalBalance.add(account.getBalance());
        }

        List<AccountBalanceItemResponse> accountDetails =
                accounts.stream()
                        .map(account -> new AccountBalanceItemResponse(
                                account.getId(),
                                account.getAccountNumber(),
                                account.getAccountType(),
                                account.getBalance(),
                                account.getStatus()
                        ))
                        .toList();

        String customerName =
                customer.getFirstName() + " " + customer.getLastName();

        return new CustomerAccountReportResponse(
                customer.getId(),
                customerName,
                accounts.size(),
                totalBalance,
                accountDetails
        );
    }

    // Deposit, withdrawal and transfer statistics

    public FinancialStatisticsResponse getFinancialStatistics(
            LocalDateTime startDate,
            LocalDateTime endDate) {

        validateDateRange(startDate, endDate);

        List<Transaction> transactions =
                transactionRepository
                        .findByCreatedAtBetweenOrderByCreatedAtDesc(
                                startDate,
                                endDate
                        );

        long depositCount = 0;
        long withdrawalCount = 0;
        long transferCount = 0;

        BigDecimal totalDeposits = BigDecimal.ZERO;
        BigDecimal totalWithdrawals = BigDecimal.ZERO;
        BigDecimal totalTransfers = BigDecimal.ZERO;
        BigDecimal totalTransactionVolume = BigDecimal.ZERO;

        for (Transaction transaction : transactions) {

            BigDecimal amount = transaction.getAmount();

            totalTransactionVolume =
                    totalTransactionVolume.add(amount);

            if (transaction.getTransactionType() == TransactionType.DEPOSIT) {

                depositCount++;
                totalDeposits = totalDeposits.add(amount);

            } else if (
                    transaction.getTransactionType()
                            == TransactionType.WITHDRAWAL) {

                withdrawalCount++;
                totalWithdrawals = totalWithdrawals.add(amount);

            } else if (
                    transaction.getTransactionType()
                            == TransactionType.TRANSFER) {

                transferCount++;
                totalTransfers = totalTransfers.add(amount);
            }
        }

        return new FinancialStatisticsResponse(
                startDate,
                endDate,
                transactions.size(),
                depositCount,
                totalDeposits,
                withdrawalCount,
                totalWithdrawals,
                transferCount,
                totalTransfers,
                totalTransactionVolume
        );
    }

    // Account activity report

    public Page<TransactionResponse> getAccountActivityReport(
            Long accountId,
            LocalDateTime startDate,
            LocalDateTime endDate,
            Pageable pageable) {

        validateDateRange(startDate, endDate);

        accountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Account not found with ID: " + accountId
                ));

        return transactionRepository.findAccountActivityBetween(
                        accountId,
                        startDate,
                        endDate,
                        pageable
                )
                .map(this::mapToResponse);
    }

    // Convert Transaction entity into existing TransactionResponse DTO

    private TransactionResponse mapToResponse(Transaction transaction) {

        return new TransactionResponse(
                transaction.getId(),
                transaction.getTransactionType(),
                transaction.getAmount(),

                transaction.getSourceAccount() != null
                        ? transaction.getSourceAccount().getAccountNumber()
                        : null,

                transaction.getDestinationAccount() != null
                        ? transaction.getDestinationAccount().getAccountNumber()
                        : null,

                transaction.getSourceBalanceAfter(),
                transaction.getDestinationBalanceAfter(),
                transaction.getCreatedAt()
        );
    }
}
