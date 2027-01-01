package com.gautam.bank.dto;

// The username is null when no login is linked to the customer.
public record LinkedLoginResponse(String username) {
}
