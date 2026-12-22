# Development roadmap

> Status: Phases 1-3 implemented. Phases 4 (AI-assisted features) and 5
> (hardening) have not been started.

## Phase 0 — Project foundation

- [x] Repository structure for backend, frontend, ai-services, docs, infra.
- [x] `.gitignore`, `.env.example`, base `docker-compose.yml`.
- [x] Initial documentation (README, CONTRIBUTING, architecture, roadmap).
- [ ] CI pipeline skeleton (build/lint checks per service).

## Phase 1 — Core data model and backend skeleton

- [x] Returns/inventory data model (`products`, `returns`; see
      [architecture.md](architecture.md)).
- [x] Spring Boot project with PostgreSQL connectivity and Flyway
      migrations.
- [x] REST endpoints to create, list (with filtering/pagination) and fetch
      a return record.
- [x] Synthetic demo dataset (650 records) seeded automatically in
      non-production use — see `backend/src/main/resources/data/README.md`.

## Phase 2 — Frontend skeleton

- [x] Vite + React + TypeScript app wired to the backend API.
- [x] Intake form for logging a returned item.
- [x] List (with filters/pagination) and detail view for returns.

## Phase 3 — Disposition workflow

- [x] Workflow states for a returned item: intake (`Requested`/`Pending`)
      → review → disposition (`approvedRoute`/`approvalStatus`/
      `recoveryValueEur`, editable from the return's detail page).
- [ ] Resale listing representation. *Not yet built*: a return approved for
      the `Resale` route currently only records that decision and its
      recovered value, not a separate listing with its own lifecycle
      (listed price, marketplace, sold date). Revisit if/when resale
      listings need to be tracked independently of the return itself.
- [x] Basic reporting on return volume, reasons, status, approved route,
      requested refunds and recovered value.

## Small increments beyond the original Phase 1-3 scope

- [x] Free-text search (return/order/customer code) and a request-date
      range filter on the returns list.
- [x] CSV export of the returns list, respecting the active filters.
- [x] "Top returned products" report (count and recovered value by
      product), surfaced on the reporting dashboard.
- [x] Product detail page: a product's own info plus every return recorded
      against it, cross-linked from the returns list and the top-products
      report.
- [x] Sortable columns on the returns list (return code, reason, status,
      approval, requested refund, request date).
- [x] Optional free-text review notes on a disposition decision.
- [x] "Days open" aging indicator on a pending return, plus a
      pending-review-7+-days count on the reporting dashboard.
- [x] Clear-filters shortcut on the returns list.
- [x] Sales-channel and approval-status filters on the returns list (and
      export), alongside the existing status/reason/approved-route filters.
- [x] "Returns by sales channel" report breakdown, plus total-units-returned
      and average-refund/average-units stat tiles on the reporting
      dashboard.
- [x] The returns list reads its initial filters from the URL, so the
      "Pending review, 7+ days" dashboard stat links straight to a
      pre-filtered list.

## Phase 4 — AI-assisted features

- [ ] FastAPI service skeleton with a defined internal API contract.
- [ ] First advisory feature (e.g. condition or category suggestion),
      surfaced for human review rather than applied automatically.

## Phase 5 — Hardening

- [ ] Role-based access control.
- [ ] Observability (logging, basic metrics).
- [ ] Deployment target beyond local Docker Compose.

Dates are intentionally omitted until there is a concrete driver (e.g. a
pilot date) to plan Phase 4/5 against.
