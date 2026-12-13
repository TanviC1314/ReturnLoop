# Development roadmap

> Status: initial foundation. The phases below describe the intended order
> of work. Nothing past Phase 0 has been started.

## Phase 0 — Project foundation (current)

- [x] Repository structure for backend, frontend, ai-services, docs, infra.
- [x] `.gitignore`, `.env.example`, base `docker-compose.yml`.
- [x] Initial documentation (README, CONTRIBUTING, architecture, roadmap).
- [ ] CI pipeline skeleton (build/lint checks per service).

## Phase 1 — Core data model and backend skeleton

- [ ] Define the returns/inventory/resale data model.
- [ ] Spring Boot project with database connectivity and migrations.
- [ ] Minimal REST endpoints to create and list a return record.

## Phase 2 — Frontend skeleton

- [ ] Vite + React + TypeScript app wired to the backend API.
- [ ] Basic intake form for logging a returned item.
- [ ] Basic list/detail view for returns.

## Phase 3 — Disposition workflow

- [ ] Workflow states for a returned item (intake → review → disposition).
- [ ] Resale listing representation.
- [ ] Basic reporting on return volume and reasons.

## Phase 4 — AI-assisted features

- [ ] FastAPI service skeleton with a defined internal API contract.
- [ ] First advisory feature (e.g. condition or category suggestion),
      surfaced for human review rather than applied automatically.

## Phase 5 — Hardening

- [ ] Role-based access control.
- [ ] Observability (logging, basic metrics).
- [ ] Deployment target beyond local Docker Compose.

Dates are intentionally omitted until Phase 1 scope is agreed; this roadmap
will be updated as priorities are set.
