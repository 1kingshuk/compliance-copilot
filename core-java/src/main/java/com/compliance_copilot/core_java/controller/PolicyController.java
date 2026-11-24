package com.compliance_copilot.core_java.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.compliance_copilot.core_java.data.DataSeeder;
import com.compliance_copilot.core_java.model.dto.PolicyRule;

@RestController
@RequestMapping("/api/policies")
public class PolicyController {

    private final DataSeeder dataSeeder;

    public PolicyController(DataSeeder dataSeeder) {
        this.dataSeeder = dataSeeder;
    }

    @GetMapping()
    public ResponseEntity<List<PolicyRule>> getPolicies(@RequestParam("activeOnly") boolean isActive) {
        var policies = dataSeeder.getPolicyRules().stream().filter(policy -> policy.isActive()==isActive).toList();
        return ResponseEntity.ok(policies);
    }
    
}
