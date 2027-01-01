
package com.gautam.bank.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

import com.gautam.bank.dto.CustomerRequest;
import com.gautam.bank.exception.DuplicateResourceException;
import com.gautam.bank.exception.ResourceNotFoundException;
import com.gautam.bank.model.Customer;
import com.gautam.bank.repository.CustomerRepository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private AuditService auditService;

    @InjectMocks
    private CustomerService customerService;

    @Test
    void shouldRegisterCustomer() {

        CustomerRequest request = createCustomerRequest();

        Customer savedCustomer =
                new Customer("Gautam", "Parmar", "gautam@example.com");

        savedCustomer.setPhoneNumber("1234567890");
        savedCustomer.setAddress("Verona, Italy");
        savedCustomer.setDateOfBirth(LocalDate.of(2000, 5, 15));

        when(customerRepository.save(any(Customer.class)))
                .thenReturn(savedCustomer);

        Customer result = customerService.registerCustomer(request);

        assertNotNull(result);
        assertEquals("Gautam", result.getFirstName());
        assertEquals("Parmar", result.getLastName());
        assertEquals("gautam@example.com", result.getEmail());

        verify(customerRepository).save(any(Customer.class));

        verify(auditService).logAction(
                "CUSTOMER_CREATED",
                "Created customer ID: null"
        );
    }

    @Test
    void shouldThrowExceptionWhenRepositoryFails() {

        CustomerRequest request = createCustomerRequest();

        when(customerRepository.save(any(Customer.class)))
                .thenThrow(new RuntimeException("DataBase Error"));

        assertThrows(
                RuntimeException.class,
                () -> customerService.registerCustomer(request)
        );

        verify(auditService, never())
                .logAction(any(String.class), any(String.class));
    }

    @Test
    void shouldNotRegisterCustomerWithExistingEmail() {

        when(customerRepository.existsByEmail("gautam@example.com"))
                .thenReturn(true);

        CustomerRequest request = createCustomerRequest();

        assertThrows(
                DuplicateResourceException.class,
                () -> customerService.registerCustomer(request)
        );

        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void shouldNotUpdateCustomerToAnotherCustomersEmail() {

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(new Customer("John", "Doe", "john@example.com")));
        when(customerRepository.existsByEmail("gautam@example.com"))
                .thenReturn(true);

        CustomerRequest request = createCustomerRequest();

        assertThrows(
                DuplicateResourceException.class,
                () -> customerService.updateCustomer(1L, request)
        );

        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void shouldReturnAllCustomers() {

        Customer customer1 =
                new Customer("Gautam", "Parmar", "gautam@example.com");

        Customer customer2 =
                new Customer("John", "Doe", "john@example.com");

        List<Customer> customers = List.of(customer1, customer2);

        when(customerRepository.findAll(Sort.by("id"))).thenReturn(customers);

        List<Customer> result = customerService.getAllCustomers();

        assertEquals(2, result.size());
        assertEquals("Gautam", result.get(0).getFirstName());
        assertEquals("John", result.get(1).getFirstName());
    }

    @Test
    void shouldReturnCustomerById() {

        Customer customer =
                new Customer("Gautam", "Parmar", "gautam@example.com");

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        Customer result = customerService.getCustomerById(1L);

        assertNotNull(result);
        assertEquals("Gautam", result.getFirstName());
        assertEquals("gautam@example.com", result.getEmail());
    }

    @Test
    void shouldThrowExceptionWhenCustomerDoesNotExist() {

        when(customerRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> customerService.getCustomerById(999L)
        );
    }

    @Test
    void shouldUpdateCustomer() {

        CustomerRequest request = createCustomerRequest();

        request.setFirstName("Gautam Updated");
        request.setEmail("updated@example.com");
        request.setPhoneNumber("9876543210");

        Customer existingCustomer =
                new Customer("Gautam", "Parmar", "gautam@example.com");

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(existingCustomer));

        when(customerRepository.save(any(Customer.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Customer result = customerService.updateCustomer(1L, request);

        assertNotNull(result);
        assertEquals("Gautam Updated", result.getFirstName());
        assertEquals("Parmar", result.getLastName());
        assertEquals("updated@example.com", result.getEmail());
        assertEquals("9876543210", result.getPhoneNumber());
        assertEquals("Verona, Italy", result.getAddress());

        verify(customerRepository).save(existingCustomer);

        verify(auditService).logAction(
                "CUSTOMER_UPDATED",
                "Updated customer ID: null"
        );
    }

    @Test
    void shouldDeleteCustomer() {

        when(customerRepository.existsById(1L)).thenReturn(true);

        customerService.deleteCustomer(1L);

        verify(customerRepository).existsById(1L);
        verify(customerRepository).deleteById(1L);

        verify(auditService).logAction(
                "CUSTOMER_DELETED",
                "Deleted customer ID: 1"
        );
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonExistingCustomer() {

        when(customerRepository.existsById(999L)).thenReturn(false);

        assertThrows(
                ResourceNotFoundException.class,
                () -> customerService.deleteCustomer(999L)
        );

        verify(customerRepository).existsById(999L);
        verify(customerRepository, never()).deleteById(999L);

        verify(auditService, never())
                .logAction(any(String.class), any(String.class));
    }

    @Test
    void shouldThrowExceptionWhenUpdatingNonExistingCustomer() {

        CustomerRequest request = createCustomerRequest();

        when(customerRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> customerService.updateCustomer(999L, request)
        );

        verify(customerRepository).findById(999L);
        verify(customerRepository, never()).save(any(Customer.class));

        verify(auditService, never())
                .logAction(any(String.class), any(String.class));
    }

    private CustomerRequest createCustomerRequest() {

        CustomerRequest request = new CustomerRequest();

        request.setFirstName("Gautam");
        request.setLastName("Parmar");
        request.setEmail("gautam@example.com");
        request.setPhoneNumber("1234567890");
        request.setAddress("Verona, Italy");
        request.setDateOfBirth(LocalDate.of(2000, 5, 15));

        return request;
    }
}
