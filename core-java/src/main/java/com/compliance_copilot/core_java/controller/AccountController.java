package com.compliance_copilot.core_java.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.compliance_copilot.core_java.data.DataSeeder;
import com.compliance_copilot.core_java.model.dto.Transaction;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final DataSeeder dataSeeder;

    public AccountController(DataSeeder dataSeeder) {
        this.dataSeeder = dataSeeder;
    }

    @GetMapping("/{account_id}/transactions")
    public ResponseEntity<List<Transaction>> fetchTransactionsByAccount(@PathVariable("account_id") UUID accountId) {
        var transactions = dataSeeder.getTransactionsForAccount(accountId);
        return ResponseEntity.ok(transactions);
    }
    
}
