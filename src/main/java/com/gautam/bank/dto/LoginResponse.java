package com.gautam.bank.dto;

import com.gautam.bank.model.UserRole;

public record LoginResponse(String token, String username, UserRole role) {
}
