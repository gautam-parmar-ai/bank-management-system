package com.gautam.bank.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gautam.bank.dto.RegisterRequest;
import com.gautam.bank.service.AuthService;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AuthService authService;
    public AdminController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/dashboard")
    public String adminDashboard() {
        return "Welcome to the Admin Dashboard!";
    }
    
    @PostMapping("/employees")
    public ResponseEntity<String> createEmployee(
            @RequestBody RegisterRequest request) {

        authService.registerEmployee(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body("Employee registered successfully");
    }
}