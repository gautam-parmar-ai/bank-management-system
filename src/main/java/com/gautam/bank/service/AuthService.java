package com.gautam.bank.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.gautam.bank.dto.LoginRequest;
import com.gautam.bank.dto.LoginResponse;
import com.gautam.bank.dto.RegisterRequest;
import com.gautam.bank.exception.DuplicateResourceException;
import com.gautam.bank.exception.ResourceNotFoundException;
import com.gautam.bank.model.AppUser;
import com.gautam.bank.model.UserRole;
import com.gautam.bank.repository.AppUserRepository;
import com.gautam.bank.security.JwtService;
import com.gautam.bank.security.LoginAttemptService;

@Service
public class AuthService {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final AuditService auditService;
    private final LoginAttemptService loginAttemptService;

    public AuthService(
            AppUserRepository appUserRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            AuditService auditService,
            LoginAttemptService loginAttemptService) {

        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.auditService = auditService;
        this.loginAttemptService = loginAttemptService;
    }

    public void register(RegisterRequest request) {

        if (appUserRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateResourceException("Username already exists");
        }

        if (appUserRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email already exists");
        }

        String encodedPassword =
                passwordEncoder.encode(request.getPassword());

        AppUser appUser = new AppUser(
                request.getUsername(),
                request.getEmail(),
                encodedPassword,
                UserRole.CUSTOMER
        );

        AppUser savedUser = appUserRepository.save(appUser);

        auditService.logAction(
                "CUSTOMER_USER_REGISTERED",
                "Registered user: " + savedUser.getUsername()
        );
    }

    public void registerEmployee(RegisterRequest request) {

        if (appUserRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateResourceException("Username already exists");
        }

        if (appUserRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email already exists");
        }

        String encodedPassword =
                passwordEncoder.encode(request.getPassword());

        AppUser employee = new AppUser(
                request.getUsername(),
                request.getEmail(),
                encodedPassword,
                UserRole.EMPLOYEE
        );

        AppUser savedEmployee = appUserRepository.save(employee);

        auditService.logAction(
                "EMPLOYEE_CREATED",
                "Created employee: " + savedEmployee.getUsername()
        );
    }

    private Authentication checkPassword(LoginRequest request) {

        loginAttemptService.checkAllowed(request.getUsername());

        try {
            Authentication authentication =
                    authenticationManager.authenticate(
                            new UsernamePasswordAuthenticationToken(
                                    request.getUsername(),
                                    request.getPassword()
                            )
                    );

            loginAttemptService.recordSuccess(request.getUsername());

            return authentication;

        } catch (AuthenticationException exception) {
            loginAttemptService.recordFailure(request.getUsername());
            throw exception;
        }
    }

    public LoginResponse login(LoginRequest request) {

        Authentication authentication = checkPassword(request);

        AppUser appUser = appUserRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        String token = jwtService.generateToken(appUser.getUsername());

        return new LoginResponse(token, appUser.getUsername(), appUser.getRole());
    }
}