# Drawdown Decision Explainer

A synthetic, public-safe demo of deterministic credit-decision validation
with plain-English, policy-grounded explanations.

**Core principle:** the rules engine decides. Explanations only describe
the rules that fired, citing the synthetic policy section for each one.
No LLM makes or changes a decision. (An optional AI explainer is a
labelled exploration stretch goal, behind a feature flag — not included
in this scaffold.)

All facilities, borrowers, limits, and policy text are invented for this
demo. No employer code or data.

## Architecture

```mermaid
flowchart LR
  UI[React + TypeScript UI] -->|POST /api/drawdowns/evaluate| API[Spring Boot REST API]
  API --> RULES[Deterministic rules engine]
  RULES --> DECISION[Decision + fired rule IDs]
  DECISION --> EXPLAIN[Template explainer<br/>cites policy sections]
  EXPLAIN --> UI
```

## Rules (see `docs/policy.md`)

| Rule | Check | Outcome if triggered |
|---|---|---|
| R1 | Borrower status must be ACTIVE | REJECTED |
| R2 | Requested amount must be > 0 | REJECTED |
| R3 | Utilization after drawdown ≤ 100% of facility limit | REJECTED |
| R4 | Utilization after drawdown > 85% | NEEDS-APPROVAL |
| R5 | Amount above approval threshold ($1,000,000) | NEEDS-APPROVAL |
| R6 | None of the above | STP-ELIGIBLE (straight-through) |

## Run it

```bash
mvn test
mvn spring-boot:run
```

```bash
curl -s -X POST localhost:8080/api/drawdowns/evaluate \
  -H 'Content-Type: application/json' \
  -d @examples/01-stp-eligible.json
```

Sample requests with expected outcomes live in `examples/`.
Frontend: `cd frontend && npm install && npm run dev` (proxies `/api` to :8080).
Or `docker compose up --build` for the API.

## Stack
Java 17 · Spring Boot 3 · JUnit 5 · React · TypeScript · Vite · Docker · GitHub Actions

## Roadmap (stretch, only if useful)
- Kafka event published per decision
- GraphQL query surface beside REST
- Optional Spring AI explainer behind a feature flag (exploration only)
