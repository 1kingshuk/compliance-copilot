package com.compliance_copilot.core_java.data;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.compliance_copilot.core_java.enums.Currency;
import com.compliance_copilot.core_java.enums.Severity;
import com.compliance_copilot.core_java.model.dto.PolicyRule;
import com.compliance_copilot.core_java.model.dto.Transaction;

@Component
public class DataSeeder {
    private static final UUID ACCOUNT_ONE =
        UUID.fromString("00000000-0000-4000-8000-000000000001");
    private static final UUID ACCOUNT_TWO =
        UUID.fromString("00000000-0000-4000-8000-000000000002");

    private final Instant scenarioTime = latestUtcTime(23, 30);
    private final List<PolicyRule> policyRules = seedPolicyRules();
    private final Map<UUID, List<Transaction>> historyByAccount = seedHistory();
    private final List<Transaction> transactionsToAnalyze = seedAnalysisTransactions();

    public List<PolicyRule> getPolicyRules() {
        return policyRules;
    }

    public List<UUID> getAccountIds() {
        return List.copyOf(historyByAccount.keySet());
    }

    public List<Transaction> getHistoricalTransactions(UUID accountId) {
        return historyByAccount.getOrDefault(accountId, List.of());
    }

    public List<Transaction> getTransactionsToAnalyze() {
        return transactionsToAnalyze;
    }

    public Optional<Transaction> getTransaction(UUID transactionId) {
        return getAllTransactions().stream()
            .filter(transaction -> transaction.transactionId().equals(transactionId))
            .findFirst();
    }

    public List<Transaction> getTransactionsForAccount(UUID accountId) {
        List<Transaction> history = historyByAccount.get(accountId);
        if (history == null) {
            return List.of();
        }

        List<Transaction> transactions = new ArrayList<>(history);
        transactionsToAnalyze.stream()
            .filter(transaction -> transaction.accountId().equals(accountId))
            .forEach(transactions::add);
        return List.copyOf(transactions);
    }

    private List<Transaction> getAllTransactions() {
        List<Transaction> transactions = new ArrayList<>();
        historyByAccount.values().forEach(transactions::addAll);
        transactions.addAll(transactionsToAnalyze);
        return transactions;
    }

    private List<PolicyRule> seedPolicyRules() {
        return List.of(
            new PolicyRule(
                "RULE-001",
                "High-value wire transfer",
                "Flag when merchant_category is WIRE_TRANSFER and amount is at least 10000 USD.",
                Severity.HIGH,
                new BigDecimal("10000"),
                true
            ),
            new PolicyRule(
                "RULE-002",
                "High-risk destination country",
                "Flag every transaction with country_code KY.",
                Severity.CRITICAL,
                null,
                true
            ),
            new PolicyRule(
                "RULE-003",
                "Transaction velocity spike",
                "Flag when at least 3 distinct transactions, including the transaction under review, fall within a rolling 24-hour window, and this count is at least 3 times the account's mean daily transaction count over the preceding 30 days. Count each transaction_id once.",
                Severity.HIGH,
                null,
                true
            ),
            new PolicyRule(
                "RULE-004",
                "Crypto exchange transaction",
                "Flag every transaction with merchant_category CRYPTO_EXCHANGE.",
                Severity.HIGH,
                null,
                true
            ),
            new PolicyRule(
                "RULE-005",
                "Off-hours transfer",
                "Flag WIRE_TRANSFER transactions whose UTC time is at or after 22:00 or before 05:00.",
                Severity.MEDIUM,
                null,
                true
            ),
            new PolicyRule(
                "RULE-006",
                "Inactive cash-like merchant review",
                "Flag unusually large cash-like merchant transactions.",
                Severity.BLOCKER,
                null,
                false
            )
        );
    }

    private Map<UUID, List<Transaction>> seedHistory() {
        Map<UUID, List<Transaction>> history = new LinkedHashMap<>();
        history.put(ACCOUNT_ONE, List.of(
            historicalTransaction("00000000-0000-4000-8000-000000001001", ACCOUNT_ONE, "72.40", "RETAIL", "US", 28, 15, 10),
            historicalTransaction("00000000-0000-4000-8000-000000001002", ACCOUNT_ONE, "98.25", "GROCERY", "US", 24, 17, 20),
            historicalTransaction("00000000-0000-4000-8000-000000001003", ACCOUNT_ONE, "145.00", "UTILITY_PAYMENT", "US", 19, 10, 0),
            historicalTransaction("00000000-0000-4000-8000-000000001004", ACCOUNT_ONE, "48.60", "RESTAURANT", "US", 13, 12, 45),
            historicalTransaction("00000000-0000-4000-8000-000000001005", ACCOUNT_ONE, "60.00", "RETAIL", "US", 8, 16, 30),
            historicalTransaction("00000000-0000-4000-8000-000000001006", ACCOUNT_ONE, "215.00", "WIRE_TRANSFER", "US", 2, 9, 0)
        ));
        history.put(ACCOUNT_TWO, List.of(
            historicalTransaction("00000000-0000-4000-8000-000000001007", ACCOUNT_TWO, "42.15", "GROCERY", "IN", 29, 8, 15),
            historicalTransaction("00000000-0000-4000-8000-000000001008", ACCOUNT_TWO, "86.00", "RETAIL", "IN", 24, 13, 40),
            historicalTransaction("00000000-0000-4000-8000-000000001009", ACCOUNT_TWO, "130.50", "UTILITY_PAYMENT", "IN", 17, 9, 30),
            historicalTransaction("00000000-0000-4000-8000-000000001010", ACCOUNT_TWO, "55.25", "RESTAURANT", "IN", 10, 19, 5),
            historicalTransaction("00000000-0000-4000-8000-000000001011", ACCOUNT_TWO, "34.99", "RETAIL", "IN", 0, 6, 0),
            historicalTransaction("00000000-0000-4000-8000-000000001012", ACCOUNT_TWO, "75.00", "ATM_WITHDRAWAL", "IN", 0, 18, 0)
        ));
        return Map.copyOf(history);
    }

    private List<Transaction> seedAnalysisTransactions() {
        Instant scenarioDay = scenarioTime;
        Instant cleanTime = scenarioDay.minus(Duration.ofHours(9));
        Instant borderlineTime = scenarioDay.minus(Duration.ofMinutes(30));

        return List.of(
            transaction(
                "00000000-0000-4000-8000-000000001013",
                ACCOUNT_ONE,
                "42.50",
                "RETAIL",
                "US",
                cleanTime
            ),
            transaction(
                "00000000-0000-4000-8000-000000001014",
                ACCOUNT_ONE,
                "9900.00",
                "WIRE_TRANSFER",
                "US",
                borderlineTime
            ),
            transaction(
                "00000000-0000-4000-8000-000000001015",
                ACCOUNT_TWO,
                "25000.00",
                "CRYPTO_EXCHANGE",
                "KY",
                scenarioTime
            )
        );
    }

    private Transaction historicalTransaction(
        String transactionId,
        UUID accountId,
        String amount,
        String merchantCategory,
        String countryCode,
        int daysAgo,
        int hour,
        int minute
    ) {
        LocalDate date = scenarioTime.atZone(ZoneOffset.UTC).toLocalDate().minusDays(daysAgo);
        Instant timestamp = date.atTime(hour, minute).toInstant(ZoneOffset.UTC);
        return transaction(transactionId, accountId, amount, merchantCategory, countryCode, timestamp);
    }

    private Transaction transaction(
        String transactionId,
        UUID accountId,
        String amount,
        String merchantCategory,
        String countryCode,
        Instant timestamp
    ) {
        return new Transaction(
            UUID.fromString(transactionId),
            accountId,
            new BigDecimal(amount),
            Currency.USD,
            merchantCategory,
            countryCode,
            timestamp
        );
    }

    private static Instant latestUtcTime(int hour, int minute) {
        Instant now = Instant.now();
        Instant candidate = LocalDate.now(ZoneOffset.UTC)
            .atTime(LocalTime.of(hour, minute))
            .toInstant(ZoneOffset.UTC);
        return candidate.isAfter(now) ? candidate.minus(Duration.ofDays(1)) : candidate;
    }
}
