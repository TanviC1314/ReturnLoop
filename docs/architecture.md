# Architecture notes

> Status: initial foundation. This document records architectural
> decisions as they are made. It is not a complete design yet.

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

## Open questions / not yet decided

- Authentication/authorization approach for staff vs. admin roles.
- Exact API contract between `backend` and `ai-services`.
- Hosting/deployment target beyond local Docker Compose.
- Database schema for returns, inventory, and resale entities.

This list will shrink — and the sections above will grow — as decisions are
made during development.
