package com.gautam.bank.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.gautam.bank.dto.OwnAccountResponse;
import com.gautam.bank.dto.OwnTransactionResponse;
import com.gautam.bank.service.CustomerPortalService;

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
