# Demo data

`returnloop_returns_seed.csv` is a **synthetic demonstration dataset**
(650 fabricated return records with invented brands, products and
codes) used to seed the local database on startup — see
`seed.DemoDataSeeder`. It contains no real This N That product,
customer, or business data.

Seeding runs automatically when the `returns` table is empty, controlled
by the `returnloop.seed-demo-data` property (default `true`; see
`application.yml` and `.env.example`). Set
`RETURNLOOP_SEED_DEMO_DATA=false` to disable it, e.g. once the database is
seeded from a real catalogue instead.
