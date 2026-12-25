package com.gautam.bank.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.gautam.bank.dto.CustomerRequest;
import com.gautam.bank.model.Customer;
import com.gautam.bank.service.CustomerService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;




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

    @GetMapping("/api/customers")
    public ResponseEntity<List<Customer>> getAllCustomers(){

        List<Customer> customers = customerService.getAllCustomers();

        return ResponseEntity.ok(customers);
    }
    
    @GetMapping("/api/customers/{id}")
     public ResponseEntity<Customer> getCustomerById(@PathVariable Long id){

        Optional<Customer> customer = customerService.getCustomerById(id);
        if (customer.isPresent()) {
            return ResponseEntity.ok(customer.get());
        }

        return ResponseEntity.notFound().build();
   }

   @PutMapping("api/customers/{id}")
    public ResponseEntity<Customer> updateCustomer(
        @PathVariable Long id,
        @Valid @RequestBody CustomerRequest request){
            Optional<Customer> updatedCustomer = customerService.updateCustomer(id, request);

            if(updatedCustomer.isPresent()){
                return ResponseEntity.ok(updatedCustomer.get());
            }
            return ResponseEntity.notFound().build();

        }
    
        @DeleteMapping("api/customers/{id}")
        public ResponseEntity<Void> deleteCustomer(@PathVariable Long id){
            boolean deleted = customerService.deleteCustomer(id);

            if(deleted){
                return ResponseEntity.noContent().build();
            }
            return ResponseEntity.notFound().build();
        }
    
    
}
