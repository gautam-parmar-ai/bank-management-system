
package com.gautam.bank.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class FinancialStatisticsResponse {

    private LocalDateTime startDate;
    private LocalDateTime endDate;

    private long totalTransactions;

    private long depositCount;
    private BigDecimal totalDeposits;

    private long withdrawalCount;
    private BigDecimal totalWithdrawals;

    private long transferCount;
    private BigDecimal totalTransfers;

    private BigDecimal totalTransactionVolume;

    public FinancialStatisticsResponse(
            LocalDateTime startDate,
            LocalDateTime endDate,
            long totalTransactions,
            long depositCount,
            BigDecimal totalDeposits,
            long withdrawalCount,
            BigDecimal totalWithdrawals,
            long transferCount,
            BigDecimal totalTransfers,
            BigDecimal totalTransactionVolume) {

        this.startDate = startDate;
        this.endDate = endDate;
        this.totalTransactions = totalTransactions;
        this.depositCount = depositCount;
        this.totalDeposits = totalDeposits;
        this.withdrawalCount = withdrawalCount;
        this.totalWithdrawals = totalWithdrawals;
        this.transferCount = transferCount;
        this.totalTransfers = totalTransfers;
        this.totalTransactionVolume = totalTransactionVolume;
    }

    public LocalDateTime getStartDate() {
        return startDate;
    }

    public LocalDateTime getEndDate() {
        return endDate;
    }

    public long getTotalTransactions() {
        return totalTransactions;
    }

    public long getDepositCount() {
        return depositCount;
    }

    public BigDecimal getTotalDeposits() {
        return totalDeposits;
    }

    public long getWithdrawalCount() {
        return withdrawalCount;
    }

    public BigDecimal getTotalWithdrawals() {
        return totalWithdrawals;
    }

    public long getTransferCount() {
        return transferCount;
    }

    public BigDecimal getTotalTransfers() {
        return totalTransfers;
    }

    public BigDecimal getTotalTransactionVolume() {
        return totalTransactionVolume;
    }
}
