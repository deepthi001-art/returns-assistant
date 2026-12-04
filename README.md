# returns-assistant

An AI support agent for an online shop that answers customer questions about returns and refunds: whether an item can be returned, how to start a return, and where a refund stands.

> **Status:** skeleton only. There is no code yet. See [progress.md](progress.md).

## Planned stack

| Part | Tech |
|------|------|
| Agent and APIs | Java 21, Spring Boot, Spring AI (Maven) |
| Policy loader | Python |
| Evals | Python |
| Database | Postgres |
| Local environment | Docker |

## Repo layout

```
.
├── docs/         design notes and decisions
├── evals/        Python eval cases and runners for the agent
├── CLAUDE.md     project rules (read before contributing)
└── progress.md   running log of what's done and what's next
```

## Ground rules

Short version (full rules in [CLAUDE.md](CLAUDE.md)):

- New code ships with tests.
- No secrets in the repo.
- Made-up data only: no real customer or order data, anywhere.
