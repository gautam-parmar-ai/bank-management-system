package com.gautam.bank.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.gautam.bank.dto.CustomerRequest;
import com.gautam.bank.model.Customer;
import com.gautam.bank.service.CustomerService;

import jakarta.validation.Valid;

@RestController
public class CustomerController {
    
    private final CustomerService customerService;

    public CustomerController(CustomerService customerService){
        this.customerService = customerService;
    }
     @PostMapping("/api/customers")
        public ResponseEntity<Customer> registerCustomer( @Valid @RequestBody CustomerRequest request){
            
            Customer savedCustomer = customerService.registerCustomer(request);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(savedCustomer);
        }
    
}
