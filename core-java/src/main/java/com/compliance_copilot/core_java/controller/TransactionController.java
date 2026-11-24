package com.compliance_copilot.core_java.controller;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.compliance_copilot.core_java.data.DataSeeder;
import com.compliance_copilot.core_java.model.dto.Transaction;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final DataSeeder dataSeeder;

    public TransactionController(DataSeeder dataSeeder) {
        this.dataSeeder = dataSeeder;
    }

    @GetMapping("/{transaction_id}")
    public ResponseEntity<Transaction> getTransactionById(@PathVariable("transaction_id") UUID transactionId) {
        var transaction = dataSeeder.getTransaction(transactionId);
        return ResponseEntity.of(transaction);
    }
    
}
