package com.gautam.bank.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.gautam.bank.model.AppUser;
import com.gautam.bank.model.UserRole;
import com.gautam.bank.repository.AppUserRepository;

/**
 * Creates the first admin when the application starts, if there isn't one yet.
 * The login details come from the environment, never from the code.
 */
@Component
public class FirstAdminCreator implements ApplicationRunner {

    private static final Logger logger = LoggerFactory.getLogger(FirstAdminCreator.class);

    // The same limits as RegisterRequest
    private static final int MIN_PASSWORD_LENGTH = 8;
    private static final int MAX_PASSWORD_LENGTH = 72;

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;
    private final String username;
    private final String email;
    private final String password;

    public FirstAdminCreator(
            AppUserRepository appUserRepository,
            PasswordEncoder passwordEncoder,
            AuditService auditService,
            @Value("${admin.username:}") String username,
            @Value("${admin.email:}") String email,
            @Value("${admin.password:}") String password) {

        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditService = auditService;
        this.username = username;
        this.email = email;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {

        if (!appUserRepository.findByRoleOrderById(UserRole.ADMIN).isEmpty()) {
            return;
        }

        if (username.isBlank() || email.isBlank() || password.isBlank()) {
            logger.warn("There is no admin yet. Set ADMIN_USERNAME, ADMIN_EMAIL and ADMIN_PASSWORD to create one.");
            return;
        }

        if (password.length() < MIN_PASSWORD_LENGTH || password.length() > MAX_PASSWORD_LENGTH) {
            logger.warn("Admin not created: ADMIN_PASSWORD must be between {} and {} characters.",
                    MIN_PASSWORD_LENGTH, MAX_PASSWORD_LENGTH);
            return;
        }

        // Never turn an existing login into an admin: someone else may own it.
        if (appUserRepository.existsByUsername(username) || appUserRepository.existsByEmail(email)) {
            logger.warn("Admin not created: ADMIN_USERNAME or ADMIN_EMAIL is already in use.");
            return;
        }

        appUserRepository.save(new AppUser(
                username,
                email,
                passwordEncoder.encode(password),
                UserRole.ADMIN
        ));

        auditService.logAction("FIRST_ADMIN_CREATED", "Created first admin: " + username);
        logger.info("Created the first admin: {}", username);
    }
}
