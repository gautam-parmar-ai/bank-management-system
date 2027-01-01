package com.gautam.bank.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.gautam.bank.model.Account;

import jakarta.persistence.LockModeType;

public interface AccountRepository extends JpaRepository<Account, Long> {

    boolean existsByAccountNumber(String accountNumber);
    List<Account> findByCustomer_IdOrderById(Long customerId);

    // Finds the account only if it belongs to this customer.
    Optional<Account> findByIdAndCustomer_Id(Long id, Long customerId);

    boolean existsByIdAndCustomer_Id(Long id, Long customerId);

    Optional<Account> findByAccountNumber(String accountNumber);

    // Reads only the ID, without loading the account. Use this before a transfer:
    // an account loaded before it is locked could hold an outdated balance.
    @Query("SELECT a.id FROM Account a WHERE a.accountNumber = :accountNumber")
    Optional<Long> findIdByAccountNumber(@Param("accountNumber") String accountNumber);

    // Locks the account row until the current transaction ends, so other requests
    // must wait before changing it. Use this before changing a balance or status.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Account a WHERE a.id = :id")
    Optional<Account> findByIdForUpdate(@Param("id") Long id);
    
}
