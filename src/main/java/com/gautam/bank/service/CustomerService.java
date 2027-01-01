package com.gautam.bank.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.gautam.bank.dto.CustomerRequest;
import com.gautam.bank.exception.DuplicateResourceException;
import com.gautam.bank.exception.ResourceNotFoundException;
import com.gautam.bank.model.Customer;
import com.gautam.bank.repository.CustomerRepository;

@Service
public class CustomerService {

    private static final Logger logger =
            LoggerFactory.getLogger(CustomerService.class);

    private final CustomerRepository customerRepository;
    private final AuditService auditService;

    public CustomerService(
            CustomerRepository customerRepository,
            AuditService auditService) {

        this.customerRepository = customerRepository;
        this.auditService = auditService;
    }

    public Customer registerCustomer(CustomerRequest request) {

        logger.debug("Customer registration method started");

        if (customerRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email already exists");
        }

        Customer customer = new Customer(
                request.getFirstName(),
                request.getLastName(),
                request.getEmail()
        );

        customer.setPhoneNumber(request.getPhoneNumber());
        customer.setAddress(request.getAddress());
        customer.setDateOfBirth(request.getDateOfBirth());

        Customer savedCustomer = customerRepository.save(customer);

        logger.info(
                "Customer registered successfully. Customer ID: {}",
                savedCustomer.getId()
        );

        auditService.logAction(
                "CUSTOMER_CREATED",
                "Created customer ID: " + savedCustomer.getId()
        );

        return savedCustomer;
    }

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll(Sort.by("id"));
    }

    public Customer getCustomerById(Long id) {

        return customerRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Customer not found with ID: " + id
                        ));
    }

    public Customer updateCustomer(Long id, CustomerRequest request) {

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Customer not found with ID: " + id
                        ));

        if (!customer.getEmail().equals(request.getEmail())
                && customerRepository.existsByEmail(request.getEmail())) {

            throw new DuplicateResourceException("Email already exists");
        }

        customer.setFirstName(request.getFirstName());
        customer.setLastName(request.getLastName());
        customer.setEmail(request.getEmail());
        customer.setPhoneNumber(request.getPhoneNumber());
        customer.setAddress(request.getAddress());
        customer.setDateOfBirth(request.getDateOfBirth());

        Customer updatedCustomer = customerRepository.save(customer);

        logger.info(
                "Customer updated successfully. Customer ID: {}",
                updatedCustomer.getId()
        );

        auditService.logAction(
                "CUSTOMER_UPDATED",
                "Updated customer ID: " + updatedCustomer.getId()
        );

        return updatedCustomer;
    }

    public void deleteCustomer(Long id) {

        if (!customerRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                    "Customer not found with ID: " + id
            );
        }

        customerRepository.deleteById(id);

        logger.info("Customer deleted successfully. Customer ID: {}", id);

        auditService.logAction(
                "CUSTOMER_DELETED",
                "Deleted customer ID: " + id
        );
    }
}