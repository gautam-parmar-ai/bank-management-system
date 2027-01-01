package com.gautam.bank.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.gautam.bank.dto.EmployeeResponse;
import com.gautam.bank.dto.EmployeeUpdateRequest;
import com.gautam.bank.exception.DuplicateResourceException;
import com.gautam.bank.exception.ResourceNotFoundException;
import com.gautam.bank.model.AppUser;
import com.gautam.bank.model.UserRole;
import com.gautam.bank.repository.AppUserRepository;




@Service
public class AdminService {

    private final AppUserRepository appUserRepository;
    private final AuditService auditService;

    public AdminService(
            AppUserRepository appUserRepository,
            AuditService auditService) {

        this.appUserRepository = appUserRepository;
        this.auditService = auditService;
    }

    public List<EmployeeResponse> getAllEmployees() {

        List<AppUser> employees =
                appUserRepository.findByRoleOrderById(UserRole.EMPLOYEE);

        return employees.stream()
                .map(this::convertToResponse)
                .toList();
    }

    public EmployeeResponse getEmployeeById(Long id) {

        AppUser employee = findEmployee(id);

        return convertToResponse(employee);
    }

    public EmployeeResponse updateEmployee(
            Long id, EmployeeUpdateRequest request) {

        AppUser employee = findEmployee(id);

        if (request.getUsername() != null
                && !request.getUsername().isBlank()) {

            if (!employee.getUsername().equals(request.getUsername())
                    && appUserRepository.existsByUsername(request.getUsername())) {

                throw new DuplicateResourceException("Username already exists");
            }

            employee.setUsername(request.getUsername());
        }

        if (request.getEmail() != null
                && !request.getEmail().isBlank()) {

            if (!employee.getEmail().equals(request.getEmail())
                    && appUserRepository.existsByEmail(request.getEmail())) {

                throw new DuplicateResourceException("Email already exists");
            }

            employee.setEmail(request.getEmail());
        }

        AppUser updatedEmployee = appUserRepository.save(employee);

        auditService.logAction(
                "EMPLOYEE_UPDATED",
                "Updated employee ID: " + id
        );

        return convertToResponse(updatedEmployee);
    }

    public EmployeeResponse deactivateEmployee(Long id) {

        AppUser employee = findEmployee(id);
        employee.setEnabled(false);

        AppUser updatedEmployee = appUserRepository.save(employee);

        auditService.logAction(
                "EMPLOYEE_DEACTIVATED",
                "Deactivated employee ID: " + id
        );

        return convertToResponse(updatedEmployee);
    }

    public EmployeeResponse activateEmployee(Long id) {

        AppUser employee = findEmployee(id);
        employee.setEnabled(true);

        AppUser updatedEmployee = appUserRepository.save(employee);

        auditService.logAction(
                "EMPLOYEE_ACTIVATED",
                "Activated employee ID: " + id
        );

        return convertToResponse(updatedEmployee);
    }

    private AppUser findEmployee(Long id) {

        AppUser employee = appUserRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Employee not found with ID: " + id
                        ));

        if (employee.getRole() != UserRole.EMPLOYEE) {
            throw new ResourceNotFoundException(
                    "Employee not found with ID: " + id
            );
        }

        return employee;
    }

    private EmployeeResponse convertToResponse(AppUser employee) {

        return new EmployeeResponse(
                employee.getId(),
                employee.getUsername(),
                employee.getEmail(),
                employee.getRole(),
                employee.isEnabled()
        );
    }
}