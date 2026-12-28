package com.gautam.bank.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gautam.bank.dto.MoneyRequest;
import com.gautam.bank.dto.TransferRequest;
import com.gautam.bank.model.Transaction;
import com.gautam.bank.service.TransactionService;

import jakarta.validation.Valid;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;



@RestController
@RequestMapping("/api/transactions")
public class TransactionController {
    
    private final TransactionService transactionService;
    
    public TransactionController(TransactionService transactionService){
        this.transactionService = transactionService;

    }

    @PostMapping("/deposit")
    public ResponseEntity<Transaction> deposit(
        @Valid @RequestBody MoneyRequest request){

            Transaction transaction = transactionService.deposit(request.getAccountId(), request.getAmount());

            return ResponseEntity.status(HttpStatus.CREATED).body(transaction);
        }
    
        @PostMapping("/withdraw")
        public ResponseEntity<Transaction> withdraw(
            @Valid @RequestBody MoneyRequest request){

                Transaction transaction = transactionService.withdraw(request.getAccountId(), request.getAmount());

                return ResponseEntity.status(HttpStatus.CREATED).body(transaction);
            }

        @PostMapping("/transfer")
        public ResponseEntity<Transaction> transfer(
            @Valid @RequestBody TransferRequest request
        ) {
            Transaction transaction = transactionService.transfer(request.getSourceAccountId(), request.getDestinationAccountId(), request.getAmount());

            return ResponseEntity.status(HttpStatus.CREATED).body(transaction);
        }
           
        
        @GetMapping("/account/{accountID}")
        public ResponseEntity<List<Transaction>> getAccountTransactions(@PathVariable("accountID") Long accountId) {

            List<Transaction> transactions = transactionService.getAccountTransactions(accountId);

            return ResponseEntity.ok(transactions);
        }
        
        
            
        
        
    
}
