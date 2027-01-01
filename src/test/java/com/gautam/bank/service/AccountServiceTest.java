package com.gautam.bank.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.gautam.bank.exception.BusinessRuleException;
import com.gautam.bank.model.Account;
import com.gautam.bank.model.AccountStatus;
import com.gautam.bank.model.AccountType;
import com.gautam.bank.model.Customer;
import com.gautam.bank.repository.AccountRepository;
import com.gautam.bank.repository.CustomerRepository;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private AuditService auditService;

    @InjectMocks
    private AccountService accountService;

    private Account account;

    @BeforeEach
    void setUp() {
        account = new Account("1000000001", AccountType.SAVINGS,
                new Customer("Alice", "Rossi", "alice@example.com"));

        when(accountRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(account));
    }

    @Test
    void shouldCloseEmptyAccount() {

        when(accountRepository.save(account)).thenReturn(account);

        accountService.closeAccount(1L);

        assertEquals(AccountStatus.CLOSED, account.getStatus());
        verify(auditService).logAction("ACCOUNT_CLOSED", "Closed account 1000000001");
    }

    @Test
    void shouldNotCloseAccountThatHoldsMoney() {

        account.deposit(new BigDecimal("50.00"));

        assertThrows(BusinessRuleException.class, () -> accountService.closeAccount(1L));

        assertEquals(AccountStatus.ACTIVE, account.getStatus());
        verify(accountRepository, never()).save(any());
    }
}
