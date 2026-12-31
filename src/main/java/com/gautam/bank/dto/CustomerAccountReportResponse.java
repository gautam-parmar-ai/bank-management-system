
package com.gautam.bank.dto;

import java.math.BigDecimal;
import java.util.List;

public class CustomerAccountReportResponse {

    private Long customerId;
    private String customerName;
    private long totalAccounts;
    private BigDecimal totalBalance;
    private List<AccountBalanceItemResponse> accounts;

    public CustomerAccountReportResponse(
            Long customerId,
            String customerName,
            long totalAccounts,
            BigDecimal totalBalance,
            List<AccountBalanceItemResponse> accounts) {

        this.customerId = customerId;
        this.customerName = customerName;
        this.totalAccounts = totalAccounts;
        this.totalBalance = totalBalance;
        this.accounts = accounts;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public long getTotalAccounts() {
        return totalAccounts;
    }

    public BigDecimal getTotalBalance() {
        return totalBalance;
    }

    public List<AccountBalanceItemResponse> getAccounts() {
        return accounts;
    }
}
