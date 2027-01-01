
package com.gautam.bank.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gautam.bank.dto.CustomerRequest;
import com.gautam.bank.dto.LinkLoginRequest;
import com.gautam.bank.dto.LinkedLoginResponse;
import com.gautam.bank.model.Customer;
import com.gautam.bank.service.CustomerLoginService;
import com.gautam.bank.service.CustomerService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/employee")
public class EmployeeController {

    private final CustomerService customerService;
    private final CustomerLoginService customerLoginService;

    public EmployeeController(
            CustomerService customerService,
            CustomerLoginService customerLoginService) {

        this.customerService = customerService;
        this.customerLoginService = customerLoginService;
    }

    @GetMapping("/dashboard")
    public String employeeDashboard() {
        return "Welcome to the Employee Dashboard!";
    }

     @GetMapping("/customers")
    public List<Customer> getAllCustomers() {
        return customerService.getAllCustomers();
    }
    @GetMapping("/customers/{id}")
    public Customer getCustomerById(@PathVariable Long id) {
        return customerService.getCustomerById(id);
    }

    @PutMapping("/customers/{id}")
    public Customer updateCustomer(
            @PathVariable Long id,
            @Valid @RequestBody CustomerRequest request) {

        return customerService.updateCustomer(id, request);
    }

    @DeleteMapping("/customers/{id}")
    public ResponseEntity<Void> deleteCustomer(@PathVariable Long id) {

        customerService.deleteCustomer(id);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/customers/{id}/login")
    public LinkedLoginResponse getLinkedLogin(@PathVariable("id") Long id) {
        return customerLoginService.getLinkedLogin(id);
    }

    // Gives a customer login access to this customer's accounts.
    @PutMapping("/customers/{id}/login")
    public ResponseEntity<Void> linkLogin(
            @PathVariable("id") Long id,
            @Valid @RequestBody LinkLoginRequest request) {

        customerLoginService.linkLogin(id, request.username());

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/customers/{id}/login")
    public ResponseEntity<Void> unlinkLogin(@PathVariable("id") Long id) {

        customerLoginService.unlinkLogin(id);

        return ResponseEntity.noContent().build();
    }
}
