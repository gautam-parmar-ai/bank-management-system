package com.gautam.bank.service;

import org.springframework.stereotype.Service;

import com.gautam.bank.dto.CustomerRequest;
import com.gautam.bank.model.Customer;
import com.gautam.bank.repository.CustomerRepository;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository){
        this.customerRepository = customerRepository;
    }
    
    public Customer registerCustomer(CustomerRequest request){
        Customer customer = new Customer(request.getFirstName(), request.getLastName(), request.getEmail());
        customer.setPhoneNumber(request.getPhoneNumber());
        customer.setAddress(request.getAddress());
        customer.setDateOfBirth(request.getDateOfBirth());

        return customerRepository.save(customer);
    }
}
