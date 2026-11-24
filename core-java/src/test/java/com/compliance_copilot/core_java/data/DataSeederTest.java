package com.compliance_copilot.core_java.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.time.ZoneOffset;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.compliance_copilot.core_java.model.dto.Transaction;

class DataSeederTest {
    private final DataSeeder dataSeeder = new DataSeeder();

    @Test
    void seedsFiveActiveRulesAndOneInactiveRule() {
        assertEquals(6, dataSeeder.getPolicyRules().size());
        assertEquals(5, dataSeeder.getPolicyRules().stream().filter(rule -> rule.isActive()).count());
        assertEquals(
            dataSeeder.getPolicyRules().size(),
            dataSeeder.getPolicyRules().stream().map(rule -> rule.ruleId()).distinct().count()
        );
    }

    @Test
    void seedsTwoHistoriesAndThreeTransactionsForAnalysis() {
        assertEquals(2, dataSeeder.getAccountIds().size());
        dataSeeder.getAccountIds().forEach(accountId ->
            assertEquals(6, dataSeeder.getHistoricalTransactions(accountId).size())
        );
        assertEquals(3, dataSeeder.getTransactionsToAnalyze().size());

        Set<UUID> transactionIds = new HashSet<>();
        dataSeeder.getAccountIds().forEach(accountId ->
            dataSeeder.getHistoricalTransactions(accountId)
                .forEach(transaction -> transactionIds.add(transaction.transactionId()))
        );
        dataSeeder.getTransactionsToAnalyze()
            .forEach(transaction -> transactionIds.add(transaction.transactionId()));
        assertEquals(15, transactionIds.size());
    }

    @Test
    void scenarioTransactionsCarryTheExpectedSignals() {
        Transaction clean = dataSeeder.getTransactionsToAnalyze().get(0);
        Transaction borderline = dataSeeder.getTransactionsToAnalyze().get(1);
        Transaction anomalous = dataSeeder.getTransactionsToAnalyze().get(2);

        assertEquals("RETAIL", clean.merchantCategory());
        assertEquals("42.50", clean.amount().toPlainString());

        assertEquals("WIRE_TRANSFER", borderline.merchantCategory());
        assertEquals("9900.00", borderline.amount().toPlainString());
        int borderlineUtcHour = borderline.timeStampUtc().atZone(ZoneOffset.UTC).getHour();
        assertTrue(borderlineUtcHour >= 22 || borderlineUtcHour < 5);

        assertEquals("CRYPTO_EXCHANGE", anomalous.merchantCategory());
        assertEquals("KY", anomalous.countryCode());

        long recentAccountTransactions = dataSeeder
            .getTransactionsForAccount(anomalous.accountId())
            .stream()
            .filter(transaction ->
                !transaction.timeStampUtc().isBefore(anomalous.timeStampUtc().minus(Duration.ofHours(24)))
                    && !transaction.timeStampUtc().isAfter(anomalous.timeStampUtc())
            )
            .count();
        assertEquals(3, recentAccountTransactions);
        assertEquals(8, dataSeeder.getTransactionsForAccount(clean.accountId()).size());
        assertEquals(7, dataSeeder.getTransactionsForAccount(anomalous.accountId()).size());
    }
}
