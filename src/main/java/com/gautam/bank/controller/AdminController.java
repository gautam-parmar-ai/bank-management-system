package com.gautam.bank.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.gautam.bank.dto.EmployeeResponse;
import com.gautam.bank.dto.EmployeeUpdateRequest;
import com.gautam.bank.dto.RegisterRequest;
import com.gautam.bank.model.AuditLog;
import com.gautam.bank.service.AdminService;
import com.gautam.bank.service.AuditService;
import com.gautam.bank.service.AuthService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AuthService authService;
    private final AdminService adminService;
    private final AuditService auditService;

    public AdminController(
            AuthService authService,
            AdminService adminService,
            AuditService auditService) {

        this.authService = authService;
        this.adminService = adminService;
        this.auditService = auditService;
    }

    @GetMapping("/dashboard")
    public String adminDashboard() {
        return "Welcome to the Admin Dashboard!";
    }

    @PostMapping("/employees")
    public ResponseEntity<String> createEmployee( @Valid @RequestBody RegisterRequest request) {

        authService.registerEmployee(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body("Employee registered successfully");
    }

    @GetMapping("/employees")
    public List<EmployeeResponse> getAllEmployees() {
        return adminService.getAllEmployees();
    }

    @GetMapping("/employees/{id}")
    public EmployeeResponse getEmployeeById(@PathVariable Long id) {
        return adminService.getEmployeeById(id);
    }

    @PutMapping("/employees/{id}")
    public EmployeeResponse updateEmployee(
            @PathVariable Long id,
            @Valid @RequestBody EmployeeUpdateRequest request) {

        return adminService.updateEmployee(id, request);
    }

    @PatchMapping("/employees/{id}/deactivate")
    public EmployeeResponse deactivateEmployee(@PathVariable Long id) {
        return adminService.deactivateEmployee(id);
    }

    @PatchMapping("/employees/{id}/activate")
    public EmployeeResponse activateEmployee(@PathVariable Long id) {
        return adminService.activateEmployee(id);
    }

    @GetMapping("/audit-logs")
    public Page<AuditLog> getAuditLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        return auditService.getLogs(PageRequest.of(page, size));
    }
}