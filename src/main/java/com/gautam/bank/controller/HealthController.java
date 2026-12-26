package com.gautam.bank.controller;

import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;


@RestController
public class HealthController {
    @GetMapping("/api/health")
    public Map<String, String> checkHealth(){
        Map<String, String> response = new HashMap<>();
        response.put("status", "up");
        response.put("message", "Bank Management System is running!");

        return response;
    }
    
    @GetMapping("/api/test-error")
    public String testError() {
        throw new RuntimeException("This is a test error");
    }
    
}
