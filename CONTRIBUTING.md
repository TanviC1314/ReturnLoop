# Contributing to ReturnLoop

Thanks for your interest in ReturnLoop. The project is in its initial
foundation stage — this guide covers the basics needed to start
contributing once development begins; it will be expanded as the services
take shape.

## Project layout

- `backend/` — Java 21, Spring Boot. Owns the PostgreSQL database.
- `frontend/` — React, TypeScript, Vite.
- `ai-services/` — Python, FastAPI. Internal service used by the backend.
- `infra/` — Local infrastructure configuration (e.g. database init
  scripts) used by `docker-compose.yml`.
- `docs/` — Architecture notes and the development roadmap.

## Prerequisites

- Java 21 (JDK) — `backend/mvnw` (the committed Maven wrapper) handles the
  rest, no local Maven install needed.
- Node.js (LTS) and npm, for `frontend/`.
- Python 3.11+, for `ai-services/`.
- Docker and Docker Compose, for running PostgreSQL and (optionally) the
  rest of the stack locally.

## Local setup

1. Clone the repository.
2. Copy `.env.example` to `.env` and adjust if needed. Never commit a real
   `.env` file.
3. Run the whole stack:
   ```
   docker compose up -d
   ```
   Or follow the `README.md` inside `backend/`, `frontend/`, or
   `ai-services/` to run that service on its own against
   `docker compose up -d postgres`.

## Branching and commits

- Branch off `main` using a short, descriptive branch name
  (e.g. `feature/intake-workflow`, `fix/return-reason-enum`).
- Write commit messages that explain *why* a change was made, not just
  what changed.
- Keep commits focused — avoid bundling unrelated changes.

## Pull requests

- Open a pull request against `main` and describe the change and its
  motivation.
- Do not include real customer, supplier, or pricing data in code,
  fixtures, commit messages, or PR descriptions. Use clearly labelled
  synthetic data for examples and tests.
- Avoid introducing speculative features or unused scaffolding — keep
  changes scoped to what is described in the PR.

## Code style

- Backend (Java): follow standard Spring Boot project conventions; prefer
  constructor injection and package-by-feature organization as the
  codebase grows.
- Frontend (TypeScript/React): follow the linting/formatting configuration
  committed in `frontend/` once added.
- AI services (Python): follow PEP 8; type hints are expected for new
  code.

## Questions

Open an issue describing what you're trying to do, especially before
starting on a larger feature, so the approach can be discussed first.
