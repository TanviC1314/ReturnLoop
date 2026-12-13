# ReturnLoop

**Returns & Resale Management Platform**

> **Project status: initial foundation.** This repository currently contains the
> project scaffold only — folder structure, tooling configuration and
> documentation. No application features are implemented yet. Development is
> upcoming; see [docs/roadmap.md](docs/roadmap.md) for planned milestones.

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

## Planned main features

None of the following are implemented yet — they describe the intended
scope once development begins. See [docs/roadmap.md](docs/roadmap.md) for
sequencing.

- Intake workflow for logging a returned item (product, reason, condition).
- Inventory tracking for returned/resale stock, distinct from primary
  sellable stock.
- Disposition workflow (restock, resale listing, refurbishment, write-off).
- Basic reporting/dashboards on return volume, reasons, and recovered value.
- AI-assisted condition/category suggestions as an optional, reviewable
  step in the intake workflow (not an automatic decision).
- Role-based access for staff vs. administrative users.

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
personal data, or similar) will be stored in this repository or its
documentation. Any real data used during development is handled outside of
version control; synthetic data used in examples or fixtures will be clearly
labelled as such.

## Getting started

Development has not started yet. Once the first services are scaffolded,
this section will include setup steps for running the backend, frontend,
AI services, and database locally via Docker Compose. In the meantime, see
[.env.example](.env.example) for the configuration keys the project expects.

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md) for development setup and
contribution guidelines.

## License

License to be determined.
