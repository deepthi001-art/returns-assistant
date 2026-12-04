# Progress

The week-by-week plan is in [docs/roadmap.md](docs/roadmap.md).

## Current status

**Paused (2026-12-04):** learning Python basics first ([Kaggle Learn: Python](https://www.kaggle.com/learn/python), lessons 1–7) before building the Olist seed script. Raw Olist files go in `data/olist/` (git-ignored).

## Log

- **2026-12-04:** Repo skeleton created (README, CLAUDE.md, progress.md, .gitignore, `docs/`, `evals/`).
- **2026-12-04:** Order service plan written ([docs/order-service-plan.md](docs/order-service-plan.md)). Returns and policies moved to a future return service. Generic conventions added to CLAUDE.md. Scope narrowed to India-only (INR).
- **2026-12-04:** Order service step 1: Maven project (Spring Boot 4.2.0, Java 21) in `order-service/`, `docker-compose.yml` with Postgres 17 on port 5433, Flyway V1 schema (customers, orders, order_items). 11 tests pass (Testcontainers).
- **2026-12-04:** Order service step 2: read-only JPA entities, `GET /api/v1/orders/{orderNumber}?email=` and `GET /api/v1/orders?email=`, ProblemDetail errors, OpenAPI spec in `docs/order-service-openapi.json` (kept in sync by a test). 34 tests pass.
- **2026-12-04:** Step 2 polish: 400 errors name the bad parameter and rule (never the value); Swagger UI and API docs only in the `dev` profile; known limitation recorded (email in query string). 39 tests pass.
- **2026-12-04:** Dev profile reads `.env` directly (no `source` step). 42 tests pass. Ran the app locally end to end.
- **2026-12-04:** `data/` git-ignored for the raw Olist download. Paused to learn Python basics before the seed script.

## Done

- Repo skeleton
- Order service plan
- Order service step 1: Maven project, docker-compose, Flyway schema
- Order service step 2: read-only order APIs

## Next

- [ ] Week 6 (security): move the email out of the URL query string (see Known limitations in the order service plan)
- [ ] CI: GitHub Actions workflow running `./mvnw test` on push and pull request
- [ ] Generate the Olist-based seed sample (about 500 orders, India-only, INR)
- [ ] Later: return service (eligibility checks, policies, the Python policy loader)
- [ ] Write the first eval scenarios with made-up orders and customers

## Open questions

- ~~Which LLM provider and model will Spring AI use?~~ **Answered:** Claude, via Spring AI.
- ~~Where does policy data live?~~ **Answered:** in the return service (Postgres + pgvector).
