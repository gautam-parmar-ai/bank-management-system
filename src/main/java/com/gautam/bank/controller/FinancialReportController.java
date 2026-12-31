
package com.gautam.bank.controller;

import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.gautam.bank.dto.CustomerAccountReportResponse;
import com.gautam.bank.dto.FinancialStatisticsResponse;
import com.gautam.bank.dto.TransactionResponse;
import com.gautam.bank.service.FinancialReportService;

@RestController
@RequestMapping("/api/employee/reports")
public class FinancialReportController {

    private final FinancialReportService reportService;

    public FinancialReportController(
            FinancialReportService reportService) {
        this.reportService = reportService;
    }

    // Transaction history report with date filtering

    @GetMapping("/transactions")
    public ResponseEntity<Page<TransactionResponse>> getTransactionReport(

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime startDate,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime endDate,

            @RequestParam(defaultValue = "0") int page,

            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);

        Page<TransactionResponse> report =
                reportService.getTransactionReport(
                        startDate,
                        endDate,
                        pageable
                );

        return ResponseEntity.ok(report);
    }

    // Customer account report

    @GetMapping("/customers/{customerId}")
    public ResponseEntity<CustomerAccountReportResponse>
            getCustomerAccountReport(
                    @PathVariable Long customerId) {

        CustomerAccountReportResponse report =
                reportService.getCustomerAccountReport(customerId);

        return ResponseEntity.ok(report);
    }

    // Deposit, withdrawal and transfer statistics

    @GetMapping("/statistics")
    public ResponseEntity<FinancialStatisticsResponse>
            getFinancialStatistics(

                    @RequestParam
                    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
                    LocalDateTime startDate,

                    @RequestParam
                    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
                    LocalDateTime endDate) {

        FinancialStatisticsResponse report =
                reportService.getFinancialStatistics(
                        startDate,
                        endDate
                );

        return ResponseEntity.ok(report);
    }

    // Account activity report

    @GetMapping("/accounts/{accountId}/activity")
    public ResponseEntity<Page<TransactionResponse>>
            getAccountActivityReport(

                    @PathVariable Long accountId,

                    @RequestParam
                    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
                    LocalDateTime startDate,

                    @RequestParam
                    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
                    LocalDateTime endDate,

                    @RequestParam(defaultValue = "0") int page,

                    @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);

        Page<TransactionResponse> report =
                reportService.getAccountActivityReport(
                        accountId,
                        startDate,
                        endDate,
                        pageable
                );

        return ResponseEntity.ok(report);
    }
}
