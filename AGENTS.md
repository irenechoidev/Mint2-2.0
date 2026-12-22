# Mint Two (v2) Backend — Workspace Rules & Architecture Brief

## Project Context
- **Goal:** Add multimodal receipt photo parsing (`ReceiptLens` feature) to Mint Two v2 for local home testing.
- **Stack:** Java 21, Spring Boot, Spring AI, Hibernate, Spring Data JPA, Spring Security, PostgreSQL, OpenAPI-generated DTOs, JUnit 5, Mockito.
- **Single Source of Truth:** `docs/receipt-extraction-schema.json` defines the Gemini-compatible JSON Schema for extracted receipt payloads.

## Branching & Git Discipline
- Keep changes isolated on feature branches: `feat/no-auth-local-mode` -> `feat/receipt-schema-and-migration` -> `feat/receipt-parser-service` -> `feat/receipt-validation`.
- One atomic commit or PR per step. Never commit API keys, `.env` files, or real household receipt photos containing card/address PII.

## Architectural Guardrails
1. **Reversible Local No-Auth Mode:** For home testing, permit all API requests via a dedicated local `SecurityFilterChain` configuration (or `@Profile("local")`) and bind data to a single fixed `LOCAL_HOUSEHOLD_USER_ID`. Keep reusable auth scaffolding intact rather than scattering bypass hacks across controllers.
2. **Staging Before Ledger Commit:** Always persist parsed receipts into `receipt_drafts` and `receipt_line_items` first. Only create final PostgreSQL `transactions` after explicit user review and confirmation.
3. **Idempotency:** Compute a SHA-256 hash on uploaded receipt image bytes so re-uploading the same photo returns the existing draft instead of calling the LLM again.
4. **Deterministic Money Math:** Use `BigDecimal` for all currency values and tax calculations. Re-verify `line_items` + discounts vs. `subtotal`, `tax_total`, `tip`, and `grand_total` in Java—do not rely on the LLM's `arithmetic_matches` boolean alone. Flag mismatches beyond `±0.02` as `NEEDS_REVIEW`.
5. **No Duplicate Schema in Prompts:** Put structure constraints in the structured-output schema config only; keep system instructions focused on grounding, nulls, inline discounts, and tax splits.

## Execution Order (Backend)
1. **Step 1:** Local no-auth mode (`LocalNoAuthSecurityConfig`, fixed `LOCAL_HOUSEHOLD_USER_ID`, `GET /api/v2/accounts` returns `200 OK` without `Authorization` header).
2. **Step 2:** Flyway SQL migration & JPA entities for `receipt_drafts` and `receipt_line_items` with SHA-256 hash uniqueness constraint.
3. **Step 3:** Spring AI `ChatClient` multimodal extraction service + typed Java 21 records + OpenAPI DTO updates.
4. **Step 4:** Deterministic `BigDecimal` reconciliation service + JUnit 5 edge-case tests (rounding, weighed items, coupons, split GST/PST).
5. **Step 5:** REST endpoints (`POST /api/v2/receipts/parse`, `GET /api/v2/receipts/{id}`, `POST /api/v2/receipts/{id}/confirm`).
6. **Step 6:** README architecture notes, fixture JSON, and CI build/test workflow.