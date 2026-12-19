# frontend

ReturnLoop's UI — React, TypeScript and Vite, talking to the backend via
its REST API (see [`../docs/architecture.md`](../docs/architecture.md)).

**Status:** Phases 2-3 implemented — returns list (with filters and
pagination), return detail with a disposition review form, an intake form,
and a basic reporting dashboard. No authentication yet (Phase 5).

## Pages

- `/` — returns list: search (return/order/customer code), status/reason/
  approved-route filters, a request-date range, pagination, and a CSV
  export of the current filters
- `/intake` — log a new return
- `/returns/:returnCode` — return + product detail, disposition review form
- `/reports` — return volume/reason/status/route summary, plus a top
  10 most-returned products table

## Local setup

1. `npm install`
2. The backend's base URL defaults to `http://localhost:8080`; override it
   by setting `VITE_API_BASE_URL` (see `../.env.example`) in a local
   `.env.local` (gitignored).
3. `npm run dev`

Or run the whole stack (Postgres + backend + frontend) with
`docker compose up -d` from the repository root.
