package com.gautam.bank.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.gautam.bank.dto.CustomerRequest;
import com.gautam.bank.exception.ResourceNotFoundException;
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

    public Customer getCustomerById(Long id){
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + id));

    }

    public Customer updateCustomer(Long id, CustomerRequest request){

        Customer customer = customerRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + id));
        

            customer.setFirstName(request.getFirstName());
            customer.setLastName(request.getLastName());
            customer.setEmail(request.getEmail());
            customer.setPhoneNumber(request.getPhoneNumber());
            customer.setAddress(request.getAddress());
            customer.setDateOfBirth(request.getDateOfBirth());

            return customerRepository.save(customer);
            
    }
    

   public void deleteCustomer(Long id){
    if(!customerRepository.existsById(id)){
        throw new ResourceNotFoundException("Customer not found with ID: " + id);
    }
    customerRepository.deleteById(id);
   }
}
