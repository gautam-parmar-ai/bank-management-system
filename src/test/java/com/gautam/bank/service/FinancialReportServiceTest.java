
package com.gautam.bank.service;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.gautam.bank.exception.BusinessRuleException;
import com.gautam.bank.exception.ResourceNotFoundException;
import com.gautam.bank.model.Account;
import com.gautam.bank.model.Customer;
import com.gautam.bank.model.Transaction;
import com.gautam.bank.repository.AccountRepository;
import com.gautam.bank.repository.CustomerRepository;
import com.gautam.bank.repository.TransactionRepository;

@ExtendWith(MockitoExtension.class)
class FinancialReportServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private FinancialReportService financialReportService;

    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private Pageable pageable;

    @BeforeEach
    void setUp() {
        startDate = LocalDateTime.of(2026, 1, 1, 0, 0);
        endDate = LocalDateTime.of(2026, 12, 31, 23, 59);
        pageable = PageRequest.of(0, 10);
    }

    @Test
    void getTransactionReportShouldReturnReport() {

        when(transactionRepository
                .findByCreatedAtBetweenOrderByCreatedAtDesc(
                        startDate, endDate, pageable))
                .thenReturn(new PageImpl<>(List.of()));

        var result = financialReportService.getTransactionReport(
                startDate, endDate, pageable);

        assertNotNull(result);

        verify(transactionRepository)
                .findByCreatedAtBetweenOrderByCreatedAtDesc(
                        startDate, endDate, pageable);
    }

    @Test
    void getTransactionReportShouldRejectNullDates() {

        assertThrows(
                BusinessRuleException.class,
                () -> financialReportService.getTransactionReport(
                        null, endDate, pageable)
        );
    }

    @Test
    void getTransactionReportShouldRejectInvalidDateRange() {

        assertThrows(
                BusinessRuleException.class,
                () -> financialReportService.getTransactionReport(
                        endDate, startDate, pageable)
        );
    }

    @Test
    void getCustomerAccountReportShouldReturnReport() {

        Customer customer = org.mockito.Mockito.mock(Customer.class);
        Account account = org.mockito.Mockito.mock(Account.class);

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        when(customer.getId()).thenReturn(1L);
        when(customer.getFirstName()).thenReturn("Test");
        when(customer.getLastName()).thenReturn("Customer");

        when(accountRepository.findByCustomer_IdOrderById(1L))
                .thenReturn(List.of(account));

        when(account.getId()).thenReturn(1L);
        when(account.getAccountNumber()).thenReturn("1234567890");
        when(account.getBalance()).thenReturn(new BigDecimal("500.00"));

        var result = financialReportService.getCustomerAccountReport(1L);

        assertNotNull(result);

        verify(customerRepository).findById(1L);
        verify(accountRepository).findByCustomer_IdOrderById(1L);
    }

    @Test
    void getCustomerAccountReportShouldThrowWhenCustomerDoesNotExist() {

        when(customerRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> financialReportService.getCustomerAccountReport(99L)
        );
    }

    @Test
    void getFinancialStatisticsShouldReturnStatistics() {

        when(transactionRepository
                .findByCreatedAtBetweenOrderByCreatedAtDesc(
                        startDate, endDate))
                .thenReturn(List.of());

        var result = financialReportService.getFinancialStatistics(
                startDate, endDate);

        assertNotNull(result);

        verify(transactionRepository)
                .findByCreatedAtBetweenOrderByCreatedAtDesc(
                        startDate, endDate);
    }

    @Test
    void getFinancialStatisticsShouldRejectInvalidDateRange() {

        assertThrows(
                BusinessRuleException.class,
                () -> financialReportService.getFinancialStatistics(
                        endDate, startDate)
        );
    }

    @Test
    void getAccountActivityReportShouldReturnReport() {

        Account account = org.mockito.Mockito.mock(Account.class);

        when(accountRepository.findById(1L))
                .thenReturn(Optional.of(account));

        when(transactionRepository.findAccountActivityBetween(
                1L, startDate, endDate, pageable))
                .thenReturn(new PageImpl<>(List.of()));

        var result = financialReportService.getAccountActivityReport(
                1L, startDate, endDate, pageable);

        assertNotNull(result);

        verify(accountRepository).findById(1L);

        verify(transactionRepository).findAccountActivityBetween(
                1L, startDate, endDate, pageable);
    }

    @Test
    void getAccountActivityReportShouldThrowWhenAccountDoesNotExist() {

        when(accountRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> financialReportService.getAccountActivityReport(
                        99L, startDate, endDate, pageable)
        );
    }
}
