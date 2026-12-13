# backend

ReturnLoop's Spring Boot API — the system of record for returns, inventory
and resale data. See [`../docs/architecture.md`](../docs/architecture.md)
for its role in the overall system.

**Status:** scaffold only. `ReturnLoopApplication` boots but exposes no
endpoints yet.

## Stack

- Java 21
- Spring Boot 3 (Web, Data JPA, Validation)
- PostgreSQL via JDBC

## Local setup (once there is something to run)

1. Copy `src/main/resources/application.yml.example` to
   `src/main/resources/application.yml` (gitignored) and adjust, or export
   the variables from `../.env.example`.
2. Start PostgreSQL: `docker compose up -d postgres` from the repository
   root.
3. Run the application with your usual Maven/IDE workflow, e.g.
   `./mvnw spring-boot:run` (Maven wrapper not yet committed — use a local
   Maven installation for now).
