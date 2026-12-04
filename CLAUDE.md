# CLAUDE.md: project rules for returns-assistant

An AI support agent for an online shop that handles returns and refunds questions.

## Stack

- **Agent and APIs:** Java 21, Spring Boot, Spring AI, built with Maven.
- **Python:** only for the policy loader and evals. Don't put agent or API logic in Python.
- **Database:** Postgres.
- **Local environment:** Docker.

## Rules (non-negotiable)

1. **Tests with new code.** Every change that adds or changes behaviour includes tests: JUnit for Java, pytest for Python. Run them and make sure they pass before calling work done.
2. **No secrets.** Never commit API keys, passwords, tokens or connection strings with credentials. Read them from environment variables. Commit only `.env.example` with placeholder values.
3. **Made-up data only.** All fixtures, seed data, eval cases, examples and docs use invented customers, orders, emails and addresses. Never use real customer or personal data.

## Conventions

- Update `progress.md` when you finish something or the plan changes.
- Design notes and decisions go in `docs/`.
- Agent eval cases and runners go in `evals/`.
