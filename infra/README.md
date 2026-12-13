# infra

Local infrastructure configuration for ReturnLoop development.

- `postgres/init/` — SQL scripts placed here run automatically when the
  `postgres` container is first created (see `docker-compose.yml`). Empty
  for now; schema migrations will likely move to a proper migration tool
  (e.g. Flyway) once the backend's data model is defined (see
  [`../docs/architecture.md`](../docs/architecture.md)).

This folder will grow to hold other local-only infrastructure config
(e.g. reverse proxy config) as it becomes necessary. It is not intended to
hold production deployment configuration.
