# Compliance Copilot — Domain & Contract Spec (v1)

## 1. System Boundary
- **core-java (Spring Boot :8080):** System of record. Owns transactions, account history, and compliance policy rules.
- **ai-python (FastAPI :8000):** Stateless risk analyzer. Fetches context from `core-java`, invokes LLM with structured outputs, and returns a validated `RiskAssessment`.

---

## 2. Payloads

### A. `Transaction` (Owned by `core-java`)
Represents a single financial transaction submitted for review.

| Field | Type | Constraints / Notes |
| :--- | :--- | :--- |
| `transaction_id` | `string` (UUID) | Required, unique. Canonical lowercase hyphenated RFC 4122 text |
| `account_id` | `string` (UUID) | Required. Canonical lowercase hyphenated RFC 4122 text |
| `amount` | `string` (Decimal) | Strictly > 0. JSON representation is a decimal string matching `^(0|[1-9][0-9]{0,17})(\.[0-9]{1,6})?$`; no signs, exponent notation, leading zeroes, NaN, or infinity. Serialized as string to avoid IEEE-754 float precision loss (maps to Java `BigDecimal` / Python Pydantic `Decimal`). Maximum 18 integer digits and 6 fractional digits. `null` is prohibited |
| `currency` | `string` (Enum) | Closed ISO-4217 code set (`USD`, `INR`, `EUR`, `GBP`). Values are case-sensitive |
| `merchant_category` | `string` | e.g., `WIRE_TRANSFER`, `CRYPTO_EXCHANGE`, `RETAIL` |
| `country_code` | `string` | ISO-3166 2-letter code (e.g., `IN`, `US`, `KY`) |
| `timestamp_utc` | `string` (ISO-8601) | Always UTC. Use RFC 3339 with seconds and a literal `Z` suffix, for example `2026-11-19T08:00:00Z`. Java maps this to `Instant`; Python maps this to a timezone-aware `datetime`. Naive datetimes and offsets other than `Z` are rejected |

---

### B. `PolicyRule` (Owned by `core-java`)
Represents a compliance rule the LLM must evaluate transactions against.

| Field | Type | Constraints / Notes |
| :--- | :--- | :--- |
| `rule_id` | `string` | Stable uppercase ID such as `RULE-001`; unique within the input; serialized in policy order |
| `name` | `string` | Short human-readable title |
| `description` | `string` | Plain-English rule text the LLM will read |
| `severity` | `string` (Enum) | Closed case-sensitive values: `LOW`, `MEDIUM`, `HIGH`, `CRITICAL`, `BLOCKER` |
| `threshold_amount` | `string (Decimal) \| null` | Optional only for amount-based rules. When present, use the `amount` string format with the same precision and scale limits and must be > 0. It is expressed in the same currency as the transaction and must not be supplied for currency-independent rules |
| `is_active` | strict `boolean` | JSON `true` or `false` only. Only active rules should be evaluated |

---

### C. `RiskAssessment` (Owned by `ai-python` — LLM Structured Output)
The strict JSON contract the LLM MUST return. No raw markdown allowed.

| Field | Type | Constraints / Notes |
| :--- | :--- | :--- |
| `transaction_id` | `string` (UUID) | Strictly echo the canonical input transaction ID |
| `risk_score` | strict `int` | Integer type with range 0–100. JSON strings and integral/fractional floats are invalid |
| `decision` | `string` (Enum) | Closed case-sensitive Enum: `APPROVE`, `FLAG_FOR_REVIEW`, `BLOCK`. Deterministically derived after rule evaluation |
| `requires_human_approval` | strict `boolean` | JSON `true` or `false` only. MUST be `true` when `decision != APPROVE` or `risk_score >= 80`; otherwise `false` |
| `flagged_rule_ids` | `list[string]` | Empty list `[]` if clean. Each value must be unique and belong to an active rule in the input. IDs must not be hallucinated |
| `reasoning` | `string` | 1–2 sentences, maximum 400 Unicode code points. Must reference only supplied transaction facts and valid flagged rule IDs; must not invent evidence, account history, or policy outcomes |

---

## 3. Edge Cases & Failure Semantics
- **Spring Boot timeout / 5xx:** FastAPI must NOT call the LLM; return `503 Service Unavailable`.
- **Transaction not found (404):** FastAPI propagates `404` cleanly.
- **LLM returns invalid JSON or breaks bounds:** FastAPI retries the same request once with validation-error feedback. If the retry is also invalid or exceeds bounds, return `502 Bad Gateway`. The fallback must not invent or partially apply a risk assessment.

## 4. HTTP Endpoints (Week 1)

### `core-java` (`http://localhost:8080`)
- `GET /health` -> `{"status": "UP"}`
- `GET /api/transactions/{transaction_id}` -> `Transaction` (`404` if not found)
- `GET /api/accounts/{account_id}/transactions` -> `list[Transaction]` (`404` if account not found)
- `GET /api/policies?activeOnly=true` -> `list[PolicyRule]` (ordered by `rule_id`, filtered by `is_active` when `activeOnly=true`)

### `ai-python` (`http://localhost:8000`)
- `GET /health` -> `{"status": "ok", "core_java": "UP"}`
- `POST /ai/analyze-transaction/{transaction_id}` -> `RiskAssessment` (`404` if transaction missing, `503` if `core-java` fails/times out, `502` if LLM fails validation after 1 retry)