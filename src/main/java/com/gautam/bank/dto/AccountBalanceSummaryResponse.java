
package com.gautam.bank.dto;

import java.math.BigDecimal;
import java.util.List;

public class AccountBalanceSummaryResponse {

    private long totalAccounts;
    private long activeAccounts;
    private long frozenAccounts;
    private long closedAccounts;
    private BigDecimal totalBalance;

    private List<AccountBalanceItemResponse> accounts;

    public AccountBalanceSummaryResponse(
            long totalAccounts,
            long activeAccounts,
            long frozenAccounts,
            long closedAccounts,
            BigDecimal totalBalance,
            List<AccountBalanceItemResponse> accounts) {

        this.totalAccounts = totalAccounts;
        this.activeAccounts = activeAccounts;
        this.frozenAccounts = frozenAccounts;
        this.closedAccounts = closedAccounts;
        this.totalBalance = totalBalance;
        this.accounts = accounts;
    }

    public long getTotalAccounts() {
        return totalAccounts;
    }

    public long getActiveAccounts() {
        return activeAccounts;
    }

    public long getFrozenAccounts() {
        return frozenAccounts;
    }

    public long getClosedAccounts() {
        return closedAccounts;
    }

    public BigDecimal getTotalBalance() {
        return totalBalance;
    }

    public List<AccountBalanceItemResponse> getAccounts() {
        return accounts;
    }
}
