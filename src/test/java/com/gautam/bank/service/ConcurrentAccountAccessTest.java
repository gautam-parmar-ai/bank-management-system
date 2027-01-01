package com.gautam.bank.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.gautam.bank.exception.BusinessRuleException;
import com.gautam.bank.model.Account;
import com.gautam.bank.model.AccountType;
import com.gautam.bank.model.AppUser;
import com.gautam.bank.model.Customer;
import com.gautam.bank.model.UserRole;
import com.gautam.bank.repository.AccountRepository;
import com.gautam.bank.repository.AppUserRepository;
import com.gautam.bank.repository.CustomerRepository;
import com.gautam.bank.repository.TransactionRepository;

// Not @Transactional: the other threads couldn't see uncommitted test data.
@SpringBootTest
class ConcurrentAccountAccessTest {

    private static final int REQUESTS = 10;

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private AccountService accountService;

    @Autowired
    private CustomerPortalService customerPortalService;

    @Autowired
    private AppUserRepository appUserRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    // Nothing is rolled back here, so remove the data other tests shouldn't see.
    @AfterEach
    void deleteTestData() {
        transactionRepository.deleteAll();
        appUserRepository.deleteAll();
        accountRepository.deleteAll();
        customerRepository.deleteAll();
    }

    @Test
    void simultaneousWithdrawalsCannotOverdrawAccount() throws Exception {

        Long accountId = createAccount("3000000001", "100.00");

        List<Callable<Boolean>> withdrawals = new ArrayList<>();
        for (int i = 0; i < REQUESTS; i++) {
            withdrawals.add(() -> succeeds(() ->
                    transactionService.withdraw(accountId, new BigDecimal("80.00"))));
        }

        assertEquals(1, runTogether(withdrawals), "Only one withdrawal should succeed");
        assertBalance("20.00", accountId);
    }

    @Test
    void simultaneousCustomerTransfersCannotOverdrawAccount() throws Exception {

        Long accountId = createAccount("3000000005", "100.00");
        Long destinationId = createAccount("3000000006", "0.00");

        AppUser user = new AppUser("racer", "racer@example.com", "unused", UserRole.CUSTOMER);
        user.setCustomer(accountRepository.findById(accountId).orElseThrow().getCustomer());
        appUserRepository.save(user);

        List<Callable<Boolean>> transfers = new ArrayList<>();
        for (int i = 0; i < REQUESTS; i++) {
            transfers.add(() -> succeeds(() -> customerPortalService.transfer(
                    "racer", accountId, "3000000006", new BigDecimal("80.00"))));
        }

        assertEquals(1, runTogether(transfers), "Only one transfer should succeed");
        assertBalance("20.00", accountId);
        assertBalance("80.00", destinationId);
    }

    @Test
    void oppositeTransfersNeitherDeadlockNorLoseMoney() throws Exception {

        Long firstId = createAccount("3000000002", "1000.00");
        Long secondId = createAccount("3000000003", "1000.00");

        List<Callable<Boolean>> transfers = new ArrayList<>();
        for (int i = 0; i < REQUESTS; i++) {
            Long from = i % 2 == 0 ? firstId : secondId;
            Long to = i % 2 == 0 ? secondId : firstId;
            transfers.add(() -> succeeds(() ->
                    transactionService.transfer(from, to, new BigDecimal("10.00"))));
        }

        assertEquals(REQUESTS, runTogether(transfers), "Every transfer should succeed");

        // Equal numbers went each way, so both balances end where they started.
        assertBalance("1000.00", firstId);
        assertBalance("1000.00", secondId);
    }

    @Test
    void freezingAccountDoesNotEraseSimultaneousDeposits() throws Exception {

        Long accountId = createAccount("3000000004", "0.00");

        List<Callable<Boolean>> tasks = new ArrayList<>();
        for (int i = 0; i < REQUESTS - 1; i++) {
            tasks.add(() -> succeeds(() ->
                    transactionService.deposit(accountId, new BigDecimal("10.00"))));
        }
        tasks.add(() -> {
            accountService.freezeAccount(accountId);
            return false; // count only the deposits
        });

        int successfulDeposits = runTogether(tasks);

        // Deposits after the freeze are rejected. Every accepted one must be in the balance.
        assertBalance(successfulDeposits + "0.00", accountId);
    }

    /** Starts all tasks at the same moment and returns how many returned true. */
    private int runTogether(List<Callable<Boolean>> tasks) throws Exception {

        CountDownLatch startSignal = new CountDownLatch(1);
        List<Future<Boolean>> results = new ArrayList<>();
        int successful = 0;

        try (ExecutorService executor = Executors.newFixedThreadPool(tasks.size())) {

            for (Callable<Boolean> task : tasks) {
                results.add(executor.submit(() -> {
                    startSignal.await();
                    return task.call();
                }));
            }

            startSignal.countDown();

            for (Future<Boolean> result : results) {
                if (result.get()) {
                    successful++;
                }
            }
        }

        return successful;
    }

    // Business rejections count as "false". Any other error fails the test.
    private boolean succeeds(Runnable action) {
        try {
            action.run();
            return true;
        } catch (BusinessRuleException exception) {
            return false;
        }
    }

    private void assertBalance(String expected, Long accountId) {
        BigDecimal actual = accountRepository.findById(accountId).orElseThrow().getBalance();
        assertEquals(0, new BigDecimal(expected).compareTo(actual),
                "Expected balance " + expected + " but was " + actual);
    }

    private Long createAccount(String accountNumber, String balance) {

        Customer customer = new Customer(
                "Concurrency", "Test", accountNumber + "@example.com");
        customer.setPhoneNumber("0000000000");
        customerRepository.save(customer);

        Account account = new Account(accountNumber, AccountType.SAVINGS, customer);
        account.deposit(new BigDecimal(balance));

        return accountRepository.save(account).getId();
    }
}
