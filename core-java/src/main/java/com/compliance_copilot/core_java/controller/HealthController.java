package com.compliance_copilot.core_java.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {


    @GetMapping("/")
    public ResponseEntity<String> getHealthStatus() {
        return ResponseEntity.ok("{\"status\": \"UP\"}");
    }

    
}
