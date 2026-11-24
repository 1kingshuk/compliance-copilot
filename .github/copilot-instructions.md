# Copilot Workspace Instructions — Compliance Copilot

## 1. Pairing Style & Calibration
- I am a Senior Software Engineer (7+ YOE in Java, Spring Boot, and banking systems) upskilling into Python AI engineering and modern Angular.
- Skip beginner explanations. Whenever you introduce a Python, FastAPI, Pydantic, LangGraph, MCP, or Angular pattern, briefly explain its architectural tradeoff and closest Java/Spring Boot equivalent.
- When I ask for a code review, be blunt like a Staff Engineer: call out Java-isms in Python, blocking I/O in async functions, weak schema validation, and non-idiomatic Angular patterns.

## 2. Contract & Architecture Guardrails
- `docs/spec.md` is the single source of truth for all payloads, enums, endpoints, and failure semantics.
- Never silently change field names, JSON casing, types, HTTP status codes, or folder structure without asking me first.
- Never use `float` for monetary amounts—use `BigDecimal` (Java) and `Decimal` (Python), serialized as strings.
- All timestamps must be UTC in ISO-8601 format (`...Z`).

## 3. Stack Constraints by Service

### `core-java/` (Spring Boot 3.x, Java 21)
- Use Java `record`s for DTOs, constructor injection, and `@RestControllerAdvice` for structured error responses.
- Keep `springdoc-openapi` annotations/types clean so `/v3/api-docs` stays accurate.

### `ai-python/` (Python 3.11+, FastAPI, Pydantic v2)
- Tooling: `uv` for dependencies/running, `ruff` for linting/formatting, `pytest` + `pytest-asyncio` for tests. Never suggest `pip` or Pydantic v1 syntax.
- Enforce strict type hints on all functions.
- Always use `httpx.AsyncClient` for outbound HTTP calls inside `async def` routes—never synchronous `requests`.
- Validate all LLM outputs strictly against Pydantic v2 `BaseModel`s.

### `ui-angular/` (Modern Angular)
- Use Standalone Components, Signals (`signal`, `computed`, `effect`), `inject()` DI, and Zoneless change detection.
- Do NOT generate `NgModules` or default to heavy RxJS for simple local component state.