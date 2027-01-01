package com.gautam.bank.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gautam.bank.model.Customer;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    boolean existsByEmail(String email);
}
