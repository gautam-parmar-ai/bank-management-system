package com.gautam.bank.controller;

import java.util.List;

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

        Customer customer = customerService.getCustomerById(id);

        return ResponseEntity.ok(customer);
   }

   @PutMapping("api/customers/{id}")
    public ResponseEntity<Customer> updateCustomer(
        @PathVariable Long id,
        @Valid @RequestBody CustomerRequest request){
           Customer updatedCustomer = customerService.updateCustomer(id, request);
          
            return ResponseEntity.ok(updatedCustomer);

        }
    
        @DeleteMapping("api/customers/{id}")
        public ResponseEntity<Void> deleteCustomer(@PathVariable Long id){
            customerService.deleteCustomer(id);
            return ResponseEntity.noContent().build();
        }
    
    
}
