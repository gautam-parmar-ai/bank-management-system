package com.gautam.bank.service;

import java.util.concurrent.ThreadLocalRandom;

import org.springframework.stereotype.Service;

import com.gautam.bank.exception.ResourceNotFoundException;
import com.gautam.bank.model.Account;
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
}
