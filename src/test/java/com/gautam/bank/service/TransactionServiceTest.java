
package com.gautam.bank.service;

import com.gautam.bank.exception.BusinessRuleException;
import com.gautam.bank.exception.ResourceNotFoundException;
import com.gautam.bank.model.Account;
import com.gautam.bank.model.AccountStatus;
import com.gautam.bank.model.Transaction;
import com.gautam.bank.model.TransactionType;
import com.gautam.bank.repository.AccountRepository;
import com.gautam.bank.repository.TransactionRepository;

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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRepository transactionRepository;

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

        when(accountRepository.findById(1L))
                .thenReturn(Optional.of(account));

        when(account.getStatus())
                .thenReturn(AccountStatus.ACTIVE);

        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Transaction result = transactionService.deposit(1L, amount);

        verify(account).deposit(amount);
        verify(transactionRepository).save(any(Transaction.class));

        assertNotNull(result);
        assertEquals(TransactionType.DEPOSIT, result.getTransactionType());
        assertEquals(amount, result.getAmount());
    }

    @Test
    void shouldThrowExceptionWhenDepositingIntoNonExistingAccount() {

        when(accountRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> transactionService.deposit(999L, new BigDecimal("100.00")));

        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    @Test
    void shouldNotAllowDepositIntoInactiveAccount() {

        when(accountRepository.findById(1L))
                .thenReturn(Optional.of(account));

        when(account.getStatus())
                .thenReturn(AccountStatus.FROZEN);

        assertThrows(BusinessRuleException.class,
                () -> transactionService.deposit(1L, new BigDecimal("100.00")));

        verify(account, never()).deposit(any());
        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    @Test
    void shouldNotAllowZeroOrNegativeDeposit() {

        when(accountRepository.findById(1L))
                .thenReturn(Optional.of(account));

        when(account.getStatus())
                .thenReturn(AccountStatus.ACTIVE);

        assertThrows(BusinessRuleException.class,
                () -> transactionService.deposit(1L, BigDecimal.ZERO));

        assertThrows(BusinessRuleException.class,
                () -> transactionService.deposit(1L, new BigDecimal("-100.00")));

        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    // =========================
    // WITHDRAWAL TESTS
    // =========================

    @Test
    void shouldWithdrawMoneySuccessfully() {

        BigDecimal amount = new BigDecimal("200.00");

        when(accountRepository.findById(1L))
                .thenReturn(Optional.of(account));

        when(account.getStatus())
                .thenReturn(AccountStatus.ACTIVE);

        when(account.getBalance())
                .thenReturn(new BigDecimal("500.00"));

        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Transaction result = transactionService.withdraw(1L, amount);

        verify(account).withdrawal(amount);
        verify(transactionRepository).save(any(Transaction.class));

        assertNotNull(result);
        assertEquals(TransactionType.WITHDRAWAL, result.getTransactionType());
        assertEquals(amount, result.getAmount());
    }

    @Test
    void shouldThrowExceptionWhenWithdrawingFromNonExistingAccount() {

        when(accountRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> transactionService.withdraw(999L, new BigDecimal("100.00")));

        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    @Test
    void shouldNotAllowWithdrawalFromInactiveAccount() {

        when(accountRepository.findById(1L))
                .thenReturn(Optional.of(account));

        when(account.getStatus())
                .thenReturn(AccountStatus.FROZEN);

        assertThrows(BusinessRuleException.class,
                () -> transactionService.withdraw(1L, new BigDecimal("100.00")));

        verify(account, never()).withdrawal(any());
        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    @Test
    void shouldNotAllowWithdrawalWhenBalanceIsInsufficient() {

        when(accountRepository.findById(1L))
                .thenReturn(Optional.of(account));

        when(account.getStatus())
                .thenReturn(AccountStatus.ACTIVE);

        when(account.getBalance())
                .thenReturn(new BigDecimal("100.00"));

        assertThrows(BusinessRuleException.class,
                () -> transactionService.withdraw(1L, new BigDecimal("200.00")));

        verify(account, never()).withdrawal(any());
        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    // =========================
    // TRANSFER TESTS
    // =========================

    @Test
    void shouldTransferMoneySuccessfully() {

        BigDecimal amount = new BigDecimal("100.00");

        when(accountRepository.findById(1L))
                .thenReturn(Optional.of(sourceAccount));

        when(accountRepository.findById(2L))
                .thenReturn(Optional.of(destinationAccount));

        when(sourceAccount.getStatus())
                .thenReturn(AccountStatus.ACTIVE);

        when(destinationAccount.getStatus())
                .thenReturn(AccountStatus.ACTIVE);

        when(sourceAccount.getBalance())
                .thenReturn(new BigDecimal("500.00"));

        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Transaction result = transactionService.transfer(1L, 2L, amount);

        verify(sourceAccount).withdrawal(amount);
        verify(destinationAccount).deposit(amount);
        verify(transactionRepository).save(any(Transaction.class));

        assertNotNull(result);
        assertEquals(TransactionType.TRANSFER, result.getTransactionType());
        assertEquals(amount, result.getAmount());
    }

    @Test
    void shouldThrowExceptionWhenSourceAccountDoesNotExist() {

        when(accountRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> transactionService.transfer(
                        1L, 2L, new BigDecimal("100.00")));

        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    @Test
    void shouldThrowExceptionWhenDestinationAccountDoesNotExist() {

        when(accountRepository.findById(1L))
                .thenReturn(Optional.of(sourceAccount));

        when(accountRepository.findById(2L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> transactionService.transfer(
                        1L, 2L, new BigDecimal("100.00")));

        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    @Test
    void shouldNotAllowTransferToSameAccount() {

        when(accountRepository.findById(1L))
                .thenReturn(Optional.of(sourceAccount));

        assertThrows(BusinessRuleException.class,
                () -> transactionService.transfer(
                        1L, 1L, new BigDecimal("100.00")));

        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    @Test
    void shouldNotAllowTransferWhenAnAccountIsInactive() {

        when(accountRepository.findById(1L))
                .thenReturn(Optional.of(sourceAccount));

        when(accountRepository.findById(2L))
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

        when(accountRepository.findById(1L))
                .thenReturn(Optional.of(sourceAccount));

        when(accountRepository.findById(2L))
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

        List<Transaction> transactions = List.of(
                mock(Transaction.class),
                mock(Transaction.class)
        );

        when(transactionRepository
                .findBySourceAccount_IdOrDestinationAccount_Id(1L, 1L))
                .thenReturn(transactions);

        List<Transaction> result =
                transactionService.getAccountTransactions(1L);

        assertEquals(2, result.size());

        verify(transactionRepository)
                .findBySourceAccount_IdOrDestinationAccount_Id(1L, 1L);
    }

    @Test
    void shouldReturnEmptyListWhenAccountHasNoTransactions() {

        when(accountRepository.findById(1L))
                .thenReturn(Optional.of(account));

        when(transactionRepository
                .findBySourceAccount_IdOrDestinationAccount_Id(1L, 1L))
                .thenReturn(List.of());

        List<Transaction> result =
                transactionService.getAccountTransactions(1L);

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldThrowExceptionWhenGettingTransactionsForNonExistingAccount() {

        when(accountRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> transactionService.getAccountTransactions(999L));

        verify(transactionRepository, never())
                .findBySourceAccount_IdOrDestinationAccount_Id(anyLong(), anyLong());
    }
}
