# returns-assistant

An AI support agent for an online shop that answers customer questions about returns and refunds: whether an item can be returned, how to start a return, and where a refund stands.

> **Status:** early build. The order service has read-only order APIs; seed data and the agent come next. See [progress.md](progress.md).

## Planned stack

| Part | Tech |
|------|------|
| Agent and APIs | Java 21, Spring Boot, Spring AI (Maven) |
| Data tooling (seed script, policy loader) | Python |
| Evals | Python |
| Database | Postgres |
| Local environment | Docker |

## Repo layout

```
.
├── order-service/  Java order service (stand-in for the shop's order system)
├── docs/           design notes, decisions and the order service API spec
├── evals/          Python eval cases and runners for the agent
├── CLAUDE.md       project rules (read before contributing)
└── progress.md     running log of what's done and what's next
```

## Running locally

Needs Java 21 and Docker. The database runs on port **5433**.

```sh
cp .env.example .env            # then set ORDERS_DB_PASSWORD in .env
docker compose up -d            # starts Postgres

cd order-service
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

The `dev` profile reads `.env` from the repo root by itself, so there's nothing to load into the shell first. In IntelliJ, just set **Active profiles** to `dev` on the `OrderServiceApplication` run configuration.

Then open Swagger UI at http://localhost:8080/swagger-ui.html (dev profile only).

Run the tests with `./mvnw test` in `order-service/` (Docker must be running; tests start their own Postgres).

## Ground rules

Short version (full rules in [CLAUDE.md](CLAUDE.md)):

- New code ships with tests.
- No secrets in the repo.
- Made-up data only: no real customer data or PII. Order patterns may come from the public, anonymised Olist dataset.
