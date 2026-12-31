package com.gautam.bank.service;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gautam.bank.exception.BusinessRuleException;
import com.gautam.bank.exception.ResourceNotFoundException;
import com.gautam.bank.model.Account;
import com.gautam.bank.model.AccountStatus;
import com.gautam.bank.model.AccountType;
import com.gautam.bank.model.Customer;
import com.gautam.bank.repository.AccountRepository;
import com.gautam.bank.repository.CustomerRepository;

@Service
public class AccountService {
    
    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;

    public AccountService(AccountRepository accountRepository, CustomerRepository customerRepository){
        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
    }

    //Service Logic for Account opening!

    public Account openAccount(Long customerId, AccountType accountType){
        Customer customer = customerRepository.findById(customerId)
        .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + customerId));
        
        String accountNumber = generateAccountNumber();

        Account account = new Account(accountNumber, accountType, customer);

        return accountRepository.save(account);
    }

    //Generate Account Number

    private String generateAccountNumber(){
        String accountNumber;

        do{
            long number = ThreadLocalRandom.current()
                .nextLong(1_000_000_000L, 10_000_000_000L);

            accountNumber = String.valueOf(number);
    
        }
        
        while(accountRepository.existsByAccountNumber(accountNumber));
        
        return accountNumber;
    }


    //Get all accounts


    public List<Account> getAllAccounts(){

        return accountRepository.findAll();

    }

    //Get Account by Id

    public Account getAccountById(Long id){
        Account account = accountRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("No account exists with this ID: " + id));

        return account;
    }

    //Get Accounts by Customer Id

    public List<Account> getAccountsByCustomerId(Long customerId){

        if(!customerRepository.existsById(customerId)){
            throw new ResourceNotFoundException("Customer not found with ID: " + customerId);
        }

        return accountRepository.findByCustomer_Id(customerId);
    }


    // Without the lock, saving a new status could overwrite a balance that
    // a deposit or withdrawal changed at the same moment.
    private Account lockAccount(Long id){
        return accountRepository.findByIdForUpdate(id)
            .orElseThrow(() -> new ResourceNotFoundException("No account exists with this ID: " + id));
    }

    //Freeze an account

    @Transactional
    public Account freezeAccount(Long customerId){
        
        Account account = lockAccount(customerId);

        if(account.getStatus() != AccountStatus.ACTIVE){
            throw new BusinessRuleException("Only active accounts can be frozen");
        }

        account.setStatus(AccountStatus.FROZEN);
        
        return accountRepository.save(account);
    }


    //Reactivate

    @Transactional
    public Account reactivateAccount(Long customerId){

        Account account = lockAccount(customerId);

        if(account.getStatus() != AccountStatus.FROZEN){
            throw new BusinessRuleException("Only Frozen accounts can be reactivated!");
        } 

        account.setStatus(AccountStatus.ACTIVE);

        return accountRepository.save(account);

    }

    //Close Account

    @Transactional
    public Account closeAccount(Long customerId){

        Account account = lockAccount(customerId);

        if(account.getStatus() == AccountStatus.CLOSED){
            throw new BusinessRuleException("Account is already closed");
        }

        account.setStatus(AccountStatus.CLOSED);

        return accountRepository.save(account);
    }
}
