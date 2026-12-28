package com.gautam.bank.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.gautam.bank.model.Transaction;

public interface TransactionRepository extends JpaRepository<Transaction, Long>{
    
   Page<Transaction> findBySourceAccount_IdOrDestinationAccount_IdOrderByCreatedAtDesc(
    Long sourceAccountId,
    Long destinationAccountId,
    Pageable pageable
);
}
