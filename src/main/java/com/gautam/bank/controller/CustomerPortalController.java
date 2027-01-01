package com.gautam.bank.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.gautam.bank.dto.OwnAccountResponse;
import com.gautam.bank.dto.OwnTransactionResponse;
import com.gautam.bank.dto.OwnTransferRequest;
import com.gautam.bank.service.CustomerPortalService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/customer")
public class CustomerPortalController {

    private final CustomerPortalService customerPortalService;

    public CustomerPortalController(CustomerPortalService customerPortalService) {
        this.customerPortalService = customerPortalService;
    }

    @GetMapping("/accounts")
    public List<OwnAccountResponse> getOwnAccounts(Authentication authentication) {
        return customerPortalService.getOwnAccounts(authentication.getName());
    }

    @GetMapping("/accounts/{accountId}")
    public OwnAccountResponse getOwnAccount(
            Authentication authentication,
            @PathVariable("accountId") Long accountId) {

        return customerPortalService.getOwnAccount(authentication.getName(), accountId);
    }

    @PostMapping("/accounts/{accountId}/transfers")
    @ResponseStatus(HttpStatus.CREATED)
    public OwnTransactionResponse transfer(
            Authentication authentication,
            @PathVariable("accountId") Long accountId,
            @Valid @RequestBody OwnTransferRequest request) {

        return customerPortalService.transfer(
                authentication.getName(),
                accountId,
                request.destinationAccountNumber(),
                request.amount());
    }

    @GetMapping("/accounts/{accountId}/transactions")
    public Page<OwnTransactionResponse> getOwnTransactions(
            Authentication authentication,
            @PathVariable("accountId") Long accountId,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size) {

        return customerPortalService.getOwnTransactions(
                authentication.getName(), accountId, PageRequest.of(page, size));
    }
}
