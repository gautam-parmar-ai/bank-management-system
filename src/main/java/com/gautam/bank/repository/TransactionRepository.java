package com.gautam.bank.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gautam.bank.model.Transaction;

public interface TransactionRepository extends JpaRepository<Transaction, Long>{
    
    List<Transaction> findBySourceAccount_IdOrDestinationAccount_Id(
        Long sourceAccountId,
        Long destinationAccountId);
}
