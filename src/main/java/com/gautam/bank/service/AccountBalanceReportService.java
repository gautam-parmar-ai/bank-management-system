
package com.gautam.bank.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;

import com.gautam.bank.dto.AccountBalanceItemResponse;
import com.gautam.bank.dto.AccountBalanceSummaryResponse;
import com.gautam.bank.model.Account;
import com.gautam.bank.model.AccountStatus;

@Service
public class AccountBalanceReportService {

    private final AccountService accountService;

    public AccountBalanceReportService(AccountService accountService) {
        this.accountService = accountService;
    }

    public AccountBalanceSummaryResponse generateAccountBalanceReport() {

        List<Account> accounts = accountService.getAllAccounts();

        long activeAccounts = 0;
        long frozenAccounts = 0;
        long closedAccounts = 0;

        BigDecimal totalBalance = BigDecimal.ZERO;

        for (Account account : accounts) {

            totalBalance = totalBalance.add(account.getBalance());

            if (account.getStatus() == AccountStatus.ACTIVE) {
                activeAccounts++;
            } else if (account.getStatus() == AccountStatus.FROZEN) {
                frozenAccounts++;
            } else if (account.getStatus() == AccountStatus.CLOSED) {
                closedAccounts++;
            }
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

        return new AccountBalanceSummaryResponse(
                accounts.size(),
                activeAccounts,
                frozenAccounts,
                closedAccounts,
                totalBalance,
                accountDetails
        );
    }
}
