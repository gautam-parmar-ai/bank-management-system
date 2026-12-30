package com.gautam.bank.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gautam.bank.model.AuditLog;

public interface AuditLogRepository
        extends JpaRepository<AuditLog, Long> {

    List<AuditLog> findAllByOrderByTimestampDesc();
}