# ReturnLoop

**Returns & Resale Management Platform**

> **Project status: Phases 1-3 implemented.** The core platform now runs
> end-to-end: a returns/product data model, a Spring Boot REST API, and a
> React UI covering intake, a filterable returns list, a disposition
> review workflow, and basic reporting — backed by Flyway migrations and a
> synthetic demo dataset. AI-assisted features and hardening (auth, RBAC)
> are not built yet; see [docs/roadmap.md](docs/roadmap.md) for what's next.

## The problem

Retailers and small-to-medium businesses that sell physical goods — in store,
online, or both — lose a meaningful share of revenue and margin to
**returns**: items that come back unsold, damaged, out of season, or simply
no longer wanted. Handling them well requires answering several questions at
once:

- Is the returned item eligible for resale, refurbishment, or write-off?
- What is its current condition, and does that change its resale value?
- Which channel (clearance shelf, resale marketplace, bundle, donation)
  recovers the most value for this specific item?
- How does the return affect inventory counts and reporting in real time?

Today, this is frequently done with spreadsheets, paper tags, or disconnected
point-of-sale exports. That makes it slow, error-prone, and hard to use for
trend analysis (e.g. "which products get returned the most, and why?").

## Project vision

ReturnLoop aims to be a focused, practical platform that helps a business
track a returned item from intake through to its final disposition —
restock, resale, refurbishment, or write-off — while keeping an accurate,
queryable record of inventory and resale activity.

Longer term, the platform should also be able to **assist** staff with some
of the repetitive judgment calls involved in processing returns (for
example, suggesting a likely resale category or flagging items that look
like duplicates or likely fraud patterns), without replacing human review
for the decisions that matter.

## Proposed solution

ReturnLoop is being designed as a modular system with three main
responsibilities, kept as separate services so each can evolve
independently:

1. **Core platform (backend + frontend)** — the system of record for
   returns, inventory, and resale listings, with a UI for staff to process
   items day to day.
2. **AI services** — a separate service boundary for machine-learning or
   LLM-assisted features (e.g. condition classification, resale pricing
   suggestions, anomaly detection) that can be built and deployed
   independently of the core platform.
3. **Data** — a relational database holding returns, inventory, and resale
   records, with a clear schema that both the core platform and AI services
   can query against.

## Main features

See [docs/roadmap.md](docs/roadmap.md) for what's implemented vs. planned.

- ✅ Intake workflow for logging a returned item (product, reason, condition).
- ✅ Disposition workflow (restock, resale, repair, parts recovery, recycle),
  reviewable and editable after intake.
- ✅ Basic reporting/dashboards on return volume, reasons, status, approved
  route, and recovered value.
- ⏳ Inventory tracking for returned/resale stock, distinct from primary
  sellable stock — not built yet; today a return references the product
  catalogue only.
- ⏳ AI-assisted condition/category suggestions as an optional, reviewable
  step in the intake workflow (not an automatic decision).
- ⏳ Role-based access for staff vs. administrative users.

## Technology stack

| Layer              | Technology                                   |
|--------------------|-----------------------------------------------|
| Backend            | Java 21, Spring Boot                          |
| Frontend           | React, TypeScript, Vite                      |
| Database           | PostgreSQL                                    |
| AI services        | Python, FastAPI                               |
| Dev environment    | Docker, Docker Compose                        |

## Planned architecture

```
                         ┌─────────────────────┐
                         │      Frontend         │
                         │  React + TS + Vite     │
                         └──────────┬───────────┘
                                    │ REST/JSON
                                    ▼
                         ┌─────────────────────┐
                         │       Backend          │
                         │  Java 21 + Spring Boot │
                         └──────────┬───────────┘
                           │                   │
                           │ JDBC              │ REST/JSON (internal)
                           ▼                   ▼
                 ┌──────────────────┐ ┌─────────────────────┐
                 │    PostgreSQL      │ │     AI Services       │
                 │                    │ │  Python + FastAPI      │
                 └──────────────────┘ └─────────────────────┘
```

- The **frontend** talks only to the backend's REST API.
- The **backend** owns the PostgreSQL database and is the system of record.
- **AI services** are called by the backend (not directly by the frontend)
  as an internal service, so they can be scaled, versioned, or replaced
  independently.

Further detail, as decisions are made, will be recorded in
[docs/architecture.md](docs/architecture.md).

## Repository structure

```
ReturnLoop/
├── backend/        Java 21 + Spring Boot API (system of record)
├── frontend/       React + TypeScript + Vite UI
├── ai-services/     Python + FastAPI service for ML/AI-assisted features
├── infra/          Local infrastructure config (e.g. database init)
├── docs/           Architecture notes and roadmap
├── docker-compose.yml
├── .env.example
└── CONTRIBUTING.md
```

## Data

This project is intended to be developed using **permitted real product and
inventory data from This N That**, alongside clearly identified **synthetic
demonstration records** generated for development and testing. No
confidential business data (pricing agreements, supplier terms, customer
personal data, or similar) is stored in this repository or its
documentation. The database is currently seeded on startup from a
**650-record synthetic dataset** (fabricated products, brands and codes —
see [`backend/src/main/resources/data/README.md`](backend/src/main/resources/data/README.md));
no real This N That data has been used so far. Any real data used later in
development will be handled outside of version control.

## Getting started

1. Copy `.env.example` to `.env` and adjust if needed (the defaults work
   for local Docker Compose use).
2. Run the whole stack:
   ```
   docker compose up -d
   ```
   This starts PostgreSQL, the backend (applying Flyway migrations and
   seeding the demo dataset on first run), and the frontend dev server.
3. Open the UI at <http://localhost:5173>. The API is at
   <http://localhost:8080/api> (e.g. `/api/reports/summary`).

See [`backend/README.md`](backend/README.md) and
[`frontend/README.md`](frontend/README.md) for running each service
outside Docker, and [docs/architecture.md](docs/architecture.md) for the
data model.

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md) for development setup and
contribution guidelines.

## License

License to be determined.
