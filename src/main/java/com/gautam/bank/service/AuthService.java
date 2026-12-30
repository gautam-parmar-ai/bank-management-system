package com.gautam.bank.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.gautam.bank.dto.LoginRequest;
import com.gautam.bank.dto.RegisterRequest;
import com.gautam.bank.model.AppUser;
import com.gautam.bank.model.UserRole;
import com.gautam.bank.repository.AppUserRepository;
import com.gautam.bank.security.JwtService;

@Service
public class AuthService {
    
    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
        AppUserRepository appUserRepository,
        PasswordEncoder passwordEncoder,
        AuthenticationManager authenticationManager,
        JwtService jwtService
    )
    {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public void register(RegisterRequest request) {
        if(appUserRepository.existsByUsername(request.getUsername())){
            throw new IllegalArgumentException("Username already exists");
        }
        if(appUserRepository.existsByEmail(request.getEmail())){
            throw new IllegalArgumentException("Email already exists");
        }

        String encodedPassword = passwordEncoder.encode(request.getPassword());

        AppUser appUser = new AppUser(
            request.getUsername(),
            request.getEmail(),
            encodedPassword,
            UserRole.CUSTOMER
        );

        appUserRepository.save(appUser);
    }

    //REgister Employee

    public void registerEmployee(RegisterRequest request){

        if(appUserRepository.existsByUsername(request.getUsername())){
            throw new IllegalArgumentException("Username already exists");
        }

        if(appUserRepository.existsByEmail(request.getEmail())){
            throw new IllegalArgumentException("Email already exists");
        }

        String encodedPassword = passwordEncoder.encode(request.getPassword());

        AppUser employee = new AppUser(
            request.getUsername(),
            request.getEmail(),
            encodedPassword,
            UserRole.EMPLOYEE
        );

        appUserRepository.save(employee);
    }


    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    
    public String login(LoginRequest request){
        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));

        return jwtService.generateToken(authentication.getName());
    }


}
