package com.gautam.bank.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.gautam.bank.model.AuditLog;
import com.gautam.bank.repository.AuditLogRepository;

@Service
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void logAction(String action, String description) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String username = "SYSTEM";

        if (authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken)) {

            username = authentication.getName();
        }

        AuditLog auditLog = new AuditLog(
                username,
                action,
                description
        );

        auditLogRepository.save(auditLog);
    }

    public Page<AuditLog> getLogs(Pageable pageable) {
        return auditLogRepository.findAllByOrderByTimestampDescIdDesc(pageable);
    }
}