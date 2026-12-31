package com.gautam.bank.controller;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import org.springframework.http.MediaType;

import com.gautam.bank.model.Customer;
import com.gautam.bank.service.CustomerService;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;

import org.springframework.test.context.bean.override.mockito.MockitoBean;
import com.gautam.bank.security.JwtService;
import com.gautam.bank.service.AppUserDetailsService;

import com.gautam.bank.dto.CustomerRequest;
import com.gautam.bank.exception.ResourceNotFoundException;

@WebMvcTest(CustomerController.class)
public class CustomerControllerTest {

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private AppUserDetailsService appUserDetailsService;


    @MockitoBean
    private CustomerService customerService;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldReturnAllCustomers() throws Exception {

        Customer customer1 = new Customer(
        "Gautam",
        "Parmar",
        "gautam@example.com"
        );

        Customer customer2 = new Customer(
                "John",
                "Doe",
                "john@example.com"
        );

        when(customerService.getAllCustomers())
                .thenReturn(List.of(customer1, customer2));

        mockMvc.perform(get("/api/customers"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(2))
        .andExpect(jsonPath("$[0].firstName").value("Gautam"))
        .andExpect(jsonPath("$[0].lastName").value("Parmar"))
        .andExpect(jsonPath("$[0].email").value("gautam@example.com"))
        .andExpect(jsonPath("$[1].firstName").value("John"))
        .andExpect(jsonPath("$[1].email").value("john@example.com"));
    }

    @Test
    void shouldReturnCustomerById() throws Exception{
        Customer customer = new Customer(
        "Gautam",
        "Parmar",
        "gautam@example.com"
    );  
    when(customerService.getCustomerById(1L)).thenReturn(customer);

        mockMvc.perform(get("/api/customers/1")).andExpect(status().isOk())
        .andExpect(jsonPath("$.firstName").value("Gautam"))
        .andExpect(jsonPath("$.lastName").value("Parmar"));

    }

    @Test
    void shouldRegisterCustomer() throws Exception{
        Customer customer = new Customer(
        "Gautam",
        "Parmar",
        "gautam@example.com"
    );
    when(customerService.registerCustomer(org.mockito.ArgumentMatchers.any())).thenReturn(customer);

    mockMvc.perform(post("/api/customers")
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
                {
                    "firstName": "Gautam",
                    "lastName": "Parmar",
                    "email": "gautam@example.com",
                    "phoneNumber": "1234567890",
                    "address": "Verona, Italy",
                    "dateOfBirth": "2000-05-15"
                }
                """)).andExpect(status().isCreated())
                .andExpect(jsonPath("$.firstName").value("Gautam"))
                .andExpect(jsonPath("$.lastName").value("Parmar"))
                .andExpect(jsonPath("$.email").value("gautam@example.com"));
    }
    @Test
    void shouldUpdateCustomer() throws Exception {

        Customer customer = new Customer(
                "Gautam Updated",
                "Parmar",
                "updated@example.com"
        );

        when(customerService.updateCustomer(eq(1L), any(CustomerRequest.class)))
                .thenReturn(customer);

        mockMvc.perform(put("/api/customers/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "firstName": "Gautam Updated",
                            "lastName": "Parmar",
                            "email": "updated@example.com",
                            "phoneNumber": "1234567890",
                            "address": "Verona, Italy",
                            "dateOfBirth": "2000-05-15"
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Gautam Updated"))
                .andExpect(jsonPath("$.email").value("updated@example.com"));
    }
    @Test
    void shouldDeleteCustomer() throws Exception {

        mockMvc.perform(delete("/api/customers/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldReturnBadRequestForInvalidCustomer() throws Exception {

        mockMvc.perform(post("/api/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "firstName": "",
                            "lastName": "",
                            "email": "invalid-email",
                            "phoneNumber": "",
                            "dateOfBirth": "2000-05-15"
                        }
                        """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnNotFoundForMissingCustomer() throws Exception {

        when(customerService.getCustomerById(999L))
                .thenThrow(new ResourceNotFoundException(
                        "Customer not found with ID: 999"
                ));

        mockMvc.perform(get("/api/customers/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message")
                        .value("Customer not found with ID: 999"));
    }

    @Test
    void shouldReturnNotFoundWhenDeletingMissingCustomer() throws Exception {

        doThrow(new ResourceNotFoundException(
                "Customer not found with ID: 999"
        )).when(customerService).deleteCustomer(999L);

        mockMvc.perform(delete("/api/customers/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

}