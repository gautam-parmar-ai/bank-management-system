
package com.gautam.bank.controller;

import com.gautam.bank.dto.AccountStatementResponse;
import com.gautam.bank.service.TransactionService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.springframework.test.context.bean.override.mockito.MockitoBean;
import com.gautam.bank.service.AppUserDetailsService;
import com.gautam.bank.security.JwtService;

@WebMvcTest(TransactionController.class)
class TransactionControllerTest {

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private AppUserDetailsService appUserDetailsService;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TransactionService transactionService;

    @Test
    void shouldReturnAccountStatement() throws Exception {

        AccountStatementResponse response = new AccountStatementResponse(
                "1234567890",
                "SAVINGS",
                "Gautam Parmar",
                new BigDecimal("5000.00"),
                Collections.emptyList()
        );

        when(transactionService.getAccountStatement(
                eq(1L), any(Pageable.class)
        )).thenReturn(response);

        mockMvc.perform(get("/api/transactions/account/1/statement"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountNumber").value("1234567890"))
                .andExpect(jsonPath("$.accountType").value("SAVINGS"))
                .andExpect(jsonPath("$.accountHolderName").value("Gautam Parmar"))
                .andExpect(jsonPath("$.currentBalance").value(5000.00))
                .andExpect(jsonPath("$.transactions").isArray());

        verify(transactionService).getAccountStatement(
                1L, PageRequest.of(0, 10)
        );
    }

    @Test
    void shouldSupportCustomPagination() throws Exception {

        AccountStatementResponse response = new AccountStatementResponse(
                "1234567890",
                "SAVINGS",
                "Gautam Parmar",
                new BigDecimal("5000.00"),
                Collections.emptyList()
        );

        when(transactionService.getAccountStatement(
                eq(1L), any(Pageable.class)
        )).thenReturn(response);

        mockMvc.perform(get("/api/transactions/account/1/statement")
                        .param("page", "1")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountNumber").value("1234567890"))
                .andExpect(jsonPath("$.transactions").isArray());

        verify(transactionService).getAccountStatement(
                1L, PageRequest.of(1, 5)
        );
    }
}
