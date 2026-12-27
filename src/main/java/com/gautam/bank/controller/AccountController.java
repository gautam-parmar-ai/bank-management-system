package com.gautam.bank.controller;

import org.springframework.web.bind.annotation.RestController;

import com.gautam.bank.dto.AccountRequest;
import com.gautam.bank.model.Account;
import com.gautam.bank.service.AccountService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService){
        this.accountService = accountService;
    }


    //APIS 

    @PostMapping("/api/accounts")
    public ResponseEntity<Account> openAccount(@Valid @RequestBody AccountRequest request) {
        Account account = accountService.openAccount(request.getCustomerId(), request.getAccountType());

        return ResponseEntity.status(HttpStatus.CREATED).body(account);

    }

    
    
}
