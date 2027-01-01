
package com.gautam.bank.service;

import com.gautam.bank.dto.TransactionResponse;
import com.gautam.bank.exception.BusinessRuleException;
import com.gautam.bank.exception.ResourceNotFoundException;
import com.gautam.bank.model.Account;
import com.gautam.bank.model.AccountStatus;
import com.gautam.bank.model.Transaction;
import com.gautam.bank.model.TransactionType;
import com.gautam.bank.repository.AccountRepository;
import com.gautam.bank.repository.TransactionRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private AuditService auditService;

    @InjectMocks
    private TransactionService transactionService;

    private Account account;
    private Account sourceAccount;
    private Account destinationAccount;

    @BeforeEach
    void setUp() {
        account = mock(Account.class);
        sourceAccount = mock(Account.class);
        destinationAccount = mock(Account.class);
    }

    // =========================
    // DEPOSIT TESTS
    // =========================

    @Test
    void shouldDepositMoneySuccessfully() {

        BigDecimal amount = new BigDecimal("500.00");

        when(accountRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(account));

        when(account.getStatus())
                .thenReturn(AccountStatus.ACTIVE);

        when(account.getBalance())
                .thenReturn(new BigDecimal("600.00"));

        when(account.getAccountNumber())
                .thenReturn("1111111111");

        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TransactionResponse result =
                transactionService.deposit(1L, amount);

        verify(account).deposit(amount);
        verify(transactionRepository).save(any(Transaction.class));

        assertNotNull(result);
        assertEquals(TransactionType.DEPOSIT, result.getTransactionType());
        assertEquals(amount, result.getAmount());
        assertNull(result.getSourceBalanceAfter());
        assertEquals(
                new BigDecimal("600.00"),
                result.getDestinationBalanceAfter()
        );
        assertEquals("1111111111", result.getDestinationAccountNumber());
    }

    @Test
    void shouldThrowExceptionWhenDepositingIntoNonExistingAccount() {

        when(accountRepository.findByIdForUpdate(999L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> transactionService.deposit(
                        999L, new BigDecimal("100.00")));

        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    @Test
    void shouldNotAllowDepositIntoInactiveAccount() {

        when(accountRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(account));

        when(account.getStatus())
                .thenReturn(AccountStatus.FROZEN);

        assertThrows(BusinessRuleException.class,
                () -> transactionService.deposit(
                        1L, new BigDecimal("100.00")));

        verify(account, never()).deposit(any());
        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    @Test
    void shouldNotAllowZeroOrNegativeDeposit() {

        when(accountRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(account));

        when(account.getStatus())
                .thenReturn(AccountStatus.ACTIVE);

        assertThrows(BusinessRuleException.class,
                () -> transactionService.deposit(1L, BigDecimal.ZERO));

        assertThrows(BusinessRuleException.class,
                () -> transactionService.deposit(
                        1L, new BigDecimal("-100.00")));

        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    // =========================
    // WITHDRAWAL TESTS
    // =========================

    @Test
    void shouldWithdrawMoneySuccessfully() {

        BigDecimal amount = new BigDecimal("200.00");

        when(accountRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(account));

        when(account.getStatus())
                .thenReturn(AccountStatus.ACTIVE);

        when(account.getBalance()).thenReturn(
                new BigDecimal("500.00"),
                new BigDecimal("300.00")
        );

        when(account.getAccountNumber())
                .thenReturn("1111111111");

        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TransactionResponse result =
                transactionService.withdraw(1L, amount);

        verify(account).withdrawal(amount);
        verify(transactionRepository).save(any(Transaction.class));

        assertNotNull(result);
        assertEquals(TransactionType.WITHDRAWAL, result.getTransactionType());
        assertEquals(amount, result.getAmount());
        assertEquals(
                new BigDecimal("300.00"),
                result.getSourceBalanceAfter()
        );
        assertNull(result.getDestinationBalanceAfter());
        assertEquals("1111111111", result.getSourceAccountNumber());
    }

    @Test
    void shouldThrowExceptionWhenWithdrawingFromNonExistingAccount() {

        when(accountRepository.findByIdForUpdate(999L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> transactionService.withdraw(
                        999L, new BigDecimal("100.00")));

        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    @Test
    void shouldNotAllowWithdrawalFromInactiveAccount() {

        when(accountRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(account));

        when(account.getStatus())
                .thenReturn(AccountStatus.FROZEN);

        assertThrows(BusinessRuleException.class,
                () -> transactionService.withdraw(
                        1L, new BigDecimal("100.00")));

        verify(account, never()).withdrawal(any());
        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    @Test
    void shouldNotAllowWithdrawalWhenBalanceIsInsufficient() {

        when(accountRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(account));

        when(account.getStatus())
                .thenReturn(AccountStatus.ACTIVE);

        when(account.getBalance())
                .thenReturn(new BigDecimal("100.00"));

        assertThrows(BusinessRuleException.class,
                () -> transactionService.withdraw(
                        1L, new BigDecimal("200.00")));

        verify(account, never()).withdrawal(any());
        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    // =========================
    // TRANSFER TESTS
    // =========================

    @Test
    void shouldTransferMoneySuccessfully() {

        BigDecimal amount = new BigDecimal("100.00");

        when(accountRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(sourceAccount));

        when(accountRepository.findByIdForUpdate(2L))
                .thenReturn(Optional.of(destinationAccount));

        when(sourceAccount.getStatus())
                .thenReturn(AccountStatus.ACTIVE);

        when(destinationAccount.getStatus())
                .thenReturn(AccountStatus.ACTIVE);

        when(sourceAccount.getBalance()).thenReturn(
                new BigDecimal("500.00"),
                new BigDecimal("400.00")
        );

        when(destinationAccount.getBalance())
                .thenReturn(new BigDecimal("400.00"));

        when(sourceAccount.getAccountNumber())
                .thenReturn("1111111111");

        when(destinationAccount.getAccountNumber())
                .thenReturn("2222222222");

        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TransactionResponse result =
                transactionService.transfer(1L, 2L, amount);

        verify(sourceAccount).withdrawal(amount);
        verify(destinationAccount).deposit(amount);
        verify(transactionRepository).save(any(Transaction.class));

        assertNotNull(result);
        assertEquals(TransactionType.TRANSFER, result.getTransactionType());
        assertEquals(amount, result.getAmount());

        assertEquals(
                new BigDecimal("400.00"),
                result.getSourceBalanceAfter()
        );

        assertEquals(
                new BigDecimal("400.00"),
                result.getDestinationBalanceAfter()
        );

        assertEquals("1111111111", result.getSourceAccountNumber());
        assertEquals("2222222222", result.getDestinationAccountNumber());
    }

    @Test
    void shouldThrowExceptionWhenSourceAccountDoesNotExist() {

        when(accountRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> transactionService.transfer(
                        1L, 2L, new BigDecimal("100.00")));

        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    @Test
    void shouldThrowExceptionWhenDestinationAccountDoesNotExist() {

        when(accountRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(sourceAccount));

        when(accountRepository.findByIdForUpdate(2L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> transactionService.transfer(
                        1L, 2L, new BigDecimal("100.00")));

        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    @Test
    void shouldNotAllowTransferToSameAccount() {

        when(accountRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(sourceAccount));

        assertThrows(BusinessRuleException.class,
                () -> transactionService.transfer(
                        1L, 1L, new BigDecimal("100.00")));

        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    @Test
    void shouldNotAllowTransferWhenAnAccountIsInactive() {

        when(accountRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(sourceAccount));

        when(accountRepository.findByIdForUpdate(2L))
                .thenReturn(Optional.of(destinationAccount));

        when(sourceAccount.getStatus())
                .thenReturn(AccountStatus.ACTIVE);

        when(destinationAccount.getStatus())
                .thenReturn(AccountStatus.FROZEN);

        assertThrows(BusinessRuleException.class,
                () -> transactionService.transfer(
                        1L, 2L, new BigDecimal("100.00")));

        verify(sourceAccount, never()).withdrawal(any());
        verify(destinationAccount, never()).deposit(any());
        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    @Test
    void shouldNotAllowTransferWithInsufficientBalance() {

        when(accountRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(sourceAccount));

        when(accountRepository.findByIdForUpdate(2L))
                .thenReturn(Optional.of(destinationAccount));

        when(sourceAccount.getStatus())
                .thenReturn(AccountStatus.ACTIVE);

        when(destinationAccount.getStatus())
                .thenReturn(AccountStatus.ACTIVE);

        when(sourceAccount.getBalance())
                .thenReturn(new BigDecimal("100.00"));

        assertThrows(BusinessRuleException.class,
                () -> transactionService.transfer(
                        1L, 2L, new BigDecimal("200.00")));

        verify(sourceAccount, never()).withdrawal(any());
        verify(destinationAccount, never()).deposit(any());
        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    // =========================
    // TRANSACTION HISTORY TESTS
    // =========================

    @Test
    void shouldReturnAccountTransactions() {

        when(accountRepository.findById(1L))
                .thenReturn(Optional.of(account));

        Pageable pageable = PageRequest.of(0, 10);

        Transaction firstTransaction = mock(Transaction.class);
        Transaction secondTransaction = mock(Transaction.class);

        Page<Transaction> transactionPage = new PageImpl<>(
                List.of(firstTransaction, secondTransaction)
        );

        when(transactionRepository
                .findBySourceAccount_IdOrDestinationAccount_IdOrderByCreatedAtDesc(
                        1L, 1L, pageable
                )).thenReturn(transactionPage);

        Page<TransactionResponse> result =
                transactionService.getAccountTransactions(1L, pageable);

        assertEquals(2, result.getContent().size());

        verify(transactionRepository)
                .findBySourceAccount_IdOrDestinationAccount_IdOrderByCreatedAtDesc(
                        1L, 1L, pageable
                );
    }

    @Test
    void shouldReturnEmptyListWhenAccountHasNoTransactions() {

        when(accountRepository.findById(1L))
                .thenReturn(Optional.of(account));

        Pageable pageable = PageRequest.of(0, 10);

        Page<Transaction> emptyPage = new PageImpl<>(List.of());

        when(transactionRepository
                .findBySourceAccount_IdOrDestinationAccount_IdOrderByCreatedAtDesc(
                        1L, 1L, pageable
                )).thenReturn(emptyPage);

        Page<TransactionResponse> result =
                transactionService.getAccountTransactions(1L, pageable);

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldThrowExceptionWhenGettingTransactionsForNonExistingAccount() {

        when(accountRepository.findById(999L))
                .thenReturn(Optional.empty());

        Pageable pageable = PageRequest.of(0, 10);

        assertThrows(ResourceNotFoundException.class,
                () -> transactionService.getAccountTransactions(999L, pageable));

        verify(transactionRepository, never())
                .findBySourceAccount_IdOrDestinationAccount_IdOrderByCreatedAtDesc(
                        anyLong(), anyLong(), any(Pageable.class)
                );
    }
}
