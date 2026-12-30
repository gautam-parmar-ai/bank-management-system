package com.gautam.bank.dto;

import com.gautam.bank.model.UserRole;

public class EmployeeResponse {

    private Long id;
    private String username;
    private String email;
    private UserRole role;
    private boolean enabled;

    public EmployeeResponse(
            Long id,
            String username,
            String email,
            UserRole role,
            boolean enabled) {

        this.id = id;
        this.username = username;
        this.email = email;
        this.role = role;
        this.enabled = enabled;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public UserRole getRole() {
        return role;
    }

    public boolean isEnabled() {
        return enabled;
    }
}