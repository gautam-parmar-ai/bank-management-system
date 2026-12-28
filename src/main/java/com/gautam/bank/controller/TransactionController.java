package com.gautam.bank.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gautam.bank.dto.AccountStatementResponse;
import com.gautam.bank.dto.MoneyRequest;
import com.gautam.bank.dto.TransactionResponse;
import com.gautam.bank.dto.TransferRequest;
import com.gautam.bank.service.TransactionService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.validation.Valid;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;



@RestController
@RequestMapping("/api/transactions")
public class TransactionController {
    
    private final TransactionService transactionService;
    
    public TransactionController(TransactionService transactionService){
        this.transactionService = transactionService;

    }

    @PostMapping("/deposit")
    public ResponseEntity<TransactionResponse> deposit(
        @Valid @RequestBody MoneyRequest request){

            TransactionResponse transaction = transactionService.deposit(request.getAccountId(), request.getAmount());

            return ResponseEntity.status(HttpStatus.CREATED).body(transaction);
        }
    
        @PostMapping("/withdraw")
        public ResponseEntity<TransactionResponse> withdraw(
            @Valid @RequestBody MoneyRequest request){

                TransactionResponse transaction = transactionService.withdraw(request.getAccountId(), request.getAmount());

                return ResponseEntity.status(HttpStatus.CREATED).body(transaction);
            }

        @PostMapping("/transfer")
        public ResponseEntity<TransactionResponse> transfer(
            @Valid @RequestBody TransferRequest request
        ) {
            TransactionResponse transaction = transactionService.transfer(request.getSourceAccountId(), request.getDestinationAccountId(), request.getAmount());

            return ResponseEntity.status(HttpStatus.CREATED).body(transaction);
        }
           
        
        @GetMapping("/account/{accountId}")
        public ResponseEntity<Page<TransactionResponse>> getAccountTransactions(
                @PathVariable("accountId") Long accountId,
                @RequestParam(defaultValue = "0") int page,
                @RequestParam(defaultValue = "10") int size) {

            Pageable pageable = PageRequest.of(page, size);

            Page<TransactionResponse> transactions =
                    transactionService.getAccountTransactions(accountId, pageable);

            return ResponseEntity.ok(transactions);
        }
        

        @GetMapping("/account/{accountId}/statement")
        public ResponseEntity<AccountStatementResponse> getAccountStatment(
            @PathVariable("accountId") Long accountId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

                Pageable pageable = PageRequest.of(page, size);

                AccountStatementResponse statement = transactionService.getAccountStatement(accountId, pageable);

                return ResponseEntity.ok(statement);
            }
        
        
        
            
        
        
    
}
