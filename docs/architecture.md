# Architecture notes

> Status: Phases 1-3 implemented (see [roadmap.md](roadmap.md)). This
> document records architectural decisions as they are made; AI services
> and hardening/auth are not designed yet.

## Services

| Service       | Responsibility                                               | Tech                        |
|---------------|---------------------------------------------------------------|------------------------------|
| `backend`     | System of record for returns, inventory, resale listings. Owns the database and exposes a REST API to the frontend. | Java 21, Spring Boot        |
| `frontend`    | UI for staff to process returns and view reporting.           | React, TypeScript, Vite     |
| `ai-services` | Internal service for ML/LLM-assisted features (e.g. condition classification, resale pricing suggestions). Called by `backend`, not directly by the UI. | Python, FastAPI             |
| PostgreSQL    | Relational storage for returns, inventory, and resale data.   | PostgreSQL                  |

## Design principles (current)

- **`backend` is the single system of record.** The frontend never talks to
  the database or to `ai-services` directly — everything goes through the
  backend's API. This keeps a single place responsible for authorization,
  validation, and data consistency.
- **AI-assisted features are advisory, not authoritative.** Any output from
  `ai-services` (e.g. a suggested resale category) is surfaced to a human
  for review rather than applied automatically, until there is a specific,
  reviewed reason to automate a given decision.
- **Service boundaries follow deployability, not just language.** `backend`
  and `ai-services` are separate services (not just separate folders)
  because they are expected to scale, deploy, and version independently.

## Data model (implemented)

Two tables, managed by Flyway (`backend/src/main/resources/db/migration`):

- **`products`** — the catalogue: `product_code`, `sku`, `name`, `category`,
  `brand`, `supplier_code`, `unit_cost_eur`, `retail_price_eur`. One row per
  distinct product; a product has many returns.
- **`returns`** — one row per returned item: who/what/when it came from
  (`return_code`, `order_code`, `customer_code`, `product_id`, `quantity`,
  `return_reason`, `sales_channel`, `request_date`, `received_date`), its
  condition at intake (`condition_grade`, `packaging_condition`,
  `functional_test`), and its disposition
  (`recommended_route` set at intake; `approved_route`, `approval_status`,
  `recovery_value_eur` and an optional free-text `review_notes` (added in
  `V2__add_return_review_notes.sql`) set or revised during review — see
  `ReturnService.updateDisposition`).

Categorical fields (reason, channel, status, condition, route, approval)
are validated strings against a fixed vocabulary
(`backend/.../domain/ReturnVocabulary.java`), not database or Java enums —
deliberately, so new values can be agreed and added during active
development without a schema migration. Revisit as an enum/lookup-table
once the vocabulary stabilizes.

`customer_code` and `order_code` are plain strings, not foreign keys to
their own tables: no other customer or order data is modelled yet, so a
full entity would be premature. Promote them to entities if/when the
platform needs to look up a customer's or order's other details.

## Open questions / not yet decided

- Authentication/authorization approach for staff vs. admin roles.
- Exact API contract between `backend` and `ai-services`.
- Hosting/deployment target beyond local Docker Compose.
- Whether/when a resale listing needs its own lifecycle, separate from the
  return record's `approved_route`/`recovery_value_eur` (see
  [roadmap.md](roadmap.md), Phase 3).

This list will shrink — and the sections above will grow — as decisions are
made during development.
