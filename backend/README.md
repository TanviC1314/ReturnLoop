# backend

ReturnLoop's Spring Boot API — the system of record for returns and the
product catalogue. See [`../docs/architecture.md`](../docs/architecture.md)
for its role in the overall system and its data model.

**Status:** Phases 1-3 implemented — returns/product REST API, Flyway
schema, disposition workflow, and reporting endpoints. No authentication
or AI-assisted features yet (Phases 4-5).

## Stack

- Java 21, Spring Boot 3 (Web, Data JPA, Validation, Flyway)
- PostgreSQL via JDBC

## API

- `GET /api/products`, `GET /api/products/{productCode}`
- `GET /api/products/{productCode}/returns` — every return recorded against a product
- `POST /api/returns` — log a new return
- `GET /api/returns?status=&reason=&approvedRoute=&salesChannel=&approvalStatus=&search=&requestDateFrom=&requestDateTo=&sort=&page=&size=` —
  filtered, paginated, sortable list (`search` matches return/order/customer code; `sort` is any
  plain return property plus `,asc`/`,desc`, e.g. `requestDate,desc`)
- `GET /api/returns/export?...` — same filters, as a CSV download
- `GET /api/returns/{returnCode}`
- `PATCH /api/returns/{returnCode}/disposition` — record the review outcome, with optional free-text
  review notes
- `GET /api/reports/summary` — return volume/reason/status/route/sales-channel counts and totals,
  total units returned, and a count of returns still pending review 7+ days after request
- `GET /api/reports/top-products?limit=10` — most-returned products by count, with recovered value

## Local setup

1. Start PostgreSQL: `docker compose up -d postgres` from the repository
   root (reads `../.env`; copy it from `../.env.example` first).
2. Run the application: `./mvnw spring-boot:run` (uses the committed Maven
   wrapper — no local Maven install needed).
3. On first run against an empty database, `DemoDataSeeder` loads the
   synthetic demo dataset (see `src/main/resources/data/README.md`); set
   `RETURNLOOP_SEED_DEMO_DATA=false` to skip it.

Or run the whole stack (Postgres + backend + frontend) with
`docker compose up -d` from the repository root.

## Tests

`./mvnw test` — unit tests for the service layer (vocabulary validation,
return-code generation, disposition updates, reporting aggregation).
