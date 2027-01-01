package com.gautam.bank.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gautam.bank.model.AppUser;
import com.gautam.bank.model.UserRole;


public interface AppUserRepository extends JpaRepository<AppUser, Long> {
    
    Optional<AppUser> findByUsername(String username);

    Optional<AppUser> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    Optional<AppUser> findByCustomer_Id(Long customerId);

    List<AppUser> findByRoleOrderById(UserRole role);
}
