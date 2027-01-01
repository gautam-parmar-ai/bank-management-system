package com.gautam.bank.dto;

import jakarta.validation.constraints.Email;

public class EmployeeUpdateRequest {

    private String username;
    @Email(message = "Please provide a valid email address")
    private String email;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}