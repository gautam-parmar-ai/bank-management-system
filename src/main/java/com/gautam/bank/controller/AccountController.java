package com.gautam.bank.controller;

import org.springframework.web.bind.annotation.RestController;

import com.gautam.bank.dto.AccountRequest;
import com.gautam.bank.model.Account;
import com.gautam.bank.service.AccountService;

import jakarta.validation.Valid;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;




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

    @GetMapping("/api/accounts")
    public ResponseEntity<List<Account>> getAllAccounts(){
        List<Account> accounts = accountService.getAllAccounts();

        return ResponseEntity.ok(accounts);
    }
    
    @GetMapping("/api/accounts/{id}")
    public ResponseEntity<Account> getAccountById(@PathVariable Long id){
        Account account = accountService.getAccountById(id);

        return ResponseEntity.ok(account);
    }

    @GetMapping("/api/accounts/by-number/{accountNumber}")
    public ResponseEntity<Account> getAccountByNumber(@PathVariable String accountNumber){
        Account account = accountService.getAccountByNumber(accountNumber);

        return ResponseEntity.ok(account);
    }

    @GetMapping("/api/customers/{customerId}/accounts")
    public ResponseEntity<List<Account>> getAccountByCustomerId(@PathVariable Long customerId){

        List<Account> accounts = accountService.getAccountsByCustomerId(customerId);

        return ResponseEntity.ok(accounts);
    }

    @PutMapping("api/accounts/{id}/freeze")
    public ResponseEntity<Account> freezeAccount(@PathVariable Long id){

        Account account = accountService.freezeAccount(id);

        return ResponseEntity.ok(account);
    }
    

    @PutMapping("api/accounts/{id}/reactivate")
    public ResponseEntity<Account> reactivateAccount(@PathVariable Long id){
        
        Account account = accountService.reactivateAccount(id);

        return ResponseEntity.ok(account);
    }

    @PutMapping("api/accounts/{id}/close")
    public ResponseEntity<Account> closeAccount(@PathVariable Long id){

        Account account = accountService.closeAccount(id);

        return ResponseEntity.ok(account);
    }
    
    
}
