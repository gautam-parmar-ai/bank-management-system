package com.gautam.bank.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gautam.bank.model.Account;

public interface AccountRepository extends JpaRepository<Account, Long> {

    boolean existsByAccountNumber(String accountNumber);
    
}
