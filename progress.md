# Progress

## Log

- **2026-12-04:** Repo skeleton created (README, CLAUDE.md, progress.md, .gitignore, `docs/`, `evals/`).
- **2026-12-04:** Order service plan written ([docs/order-service-plan.md](docs/order-service-plan.md)). Returns and policies moved to a future return service. Generic conventions added to CLAUDE.md. Scope narrowed to India-only (INR).

## Done

- Repo skeleton

## Next

- [ ] Order service: get the plan approved, then build it (Maven project, Flyway schema, APIs, tests)
- [ ] Add `docker-compose.yml` with Postgres
- [ ] Generate the Olist-based seed sample (about 500 orders, India-only, INR)
- [ ] Later: return service (eligibility checks, policies, the Python policy loader)
- [ ] Write the first eval scenarios with made-up orders and customers

## Open questions

- ~~Which LLM provider and model will Spring AI use?~~ **Answered:** Claude, via Spring AI.
- ~~Where does policy data live?~~ **Answered:** in the return service (Postgres + pgvector).
