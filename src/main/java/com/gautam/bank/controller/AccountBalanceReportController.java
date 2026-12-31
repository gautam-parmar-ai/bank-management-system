
package com.gautam.bank.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gautam.bank.dto.AccountBalanceSummaryResponse;
import com.gautam.bank.service.AccountBalanceReportService;

@RestController
@RequestMapping("/api/employee/reports")
public class AccountBalanceReportController {

    private final AccountBalanceReportService reportService;

    public AccountBalanceReportController(
            AccountBalanceReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/account-balances")
    public ResponseEntity<AccountBalanceSummaryResponse> getAccountBalanceReport() {

        AccountBalanceSummaryResponse report =
                reportService.generateAccountBalanceReport();

        return ResponseEntity.ok(report);
    }
}
