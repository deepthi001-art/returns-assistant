# Progress

## Log

- **2026-12-04:** Repo skeleton created (README, CLAUDE.md, progress.md, .gitignore, `docs/`, `evals/`).
- **2026-12-04:** Order service plan written ([docs/order-service-plan.md](docs/order-service-plan.md)). Returns and policies moved to a future return service. Generic conventions added to CLAUDE.md. Scope narrowed to India-only (INR).
- **2026-12-04:** Order service step 1: Maven project (Spring Boot 4.2.0, Java 21) in `order-service/`, `docker-compose.yml` with Postgres 17 on port 5433, Flyway V1 schema (customers, orders, order_items). 11 tests pass (Testcontainers).

## Done

- Repo skeleton
- Order service plan
- Order service step 1: Maven project, docker-compose, Flyway schema

## Next

- [ ] Order service step 2: JPA entities and read-only APIs (`/api/v1/orders`), with tests
- [ ] Generate the Olist-based seed sample (about 500 orders, India-only, INR)
- [ ] Later: return service (eligibility checks, policies, the Python policy loader)
- [ ] Write the first eval scenarios with made-up orders and customers

## Open questions

- ~~Which LLM provider and model will Spring AI use?~~ **Answered:** Claude, via Spring AI.
- ~~Where does policy data live?~~ **Answered:** in the return service (Postgres + pgvector).
