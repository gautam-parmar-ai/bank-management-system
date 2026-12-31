package com.gautam.bank.dto;

import jakarta.validation.constraints.NotBlank;

public record LinkLoginRequest(
        @NotBlank(message = "Username is required") String username) {
}
