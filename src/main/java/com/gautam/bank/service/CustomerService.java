package com.gautam.bank.service;

import java.util.List;
import java.util.Optional;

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

    public List<Customer> getAllCustomers(){
        return customerRepository.findAll();
    }

    public Optional<Customer> getCustomerById(Long id){
        return customerRepository.findById(id);
    }

    public Optional<Customer> updateCustomer(Long id, CustomerRequest request){

        Optional<Customer> existingCustomer = customerRepository.findById(id);
        if (existingCustomer.isPresent()) {

            Customer customer = existingCustomer.get();

            customer.setFirstName(request.getFirstName());
            customer.setLastName(request.getLastName());
            customer.setEmail(request.getEmail());
            customer.setPhoneNumber(request.getPhoneNumber());
            customer.setAddress(request.getAddress());
            customer.setDateOfBirth(request.getDateOfBirth());

            Customer updatedCustomer = customerRepository.save(customer);

            return Optional.of(updatedCustomer);
            
        }
        return Optional.empty();
    }

    public boolean deleteCustomer(Long id){
        if(!customerRepository.existsById(id)){
            return false;
        }
        customerRepository.deleteById(id);
        return true;
    }
}
