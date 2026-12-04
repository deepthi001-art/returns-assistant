# Roadmap

A 10-week plan for building the returns assistant end to end. Day-to-day status lives in [progress.md](../progress.md).

| Week | Focus | Status |
|---|---|---|
| 1 | Order service + Olist seed + CI | In progress |
| 2 | Return service rules API, docker-compose for everything, Python policy loader | Not started |
| 3 | RAG over return policies | Not started |
| 4 | Triage + agent | Not started |
| 5 | Python evals in CI | Not started |
| 6 | Quality, guardrails, cost, vision, security fixes | Not started |
| 7 | Deploy on AWS | Not started |
| 8 | MCP server | Not started |
| 9 | Kubernetes | Not started |
| 10 | Second shop, insights, demo | Not started |

## Week 1: Order service + Olist seed + CI

- Order service: read-only order APIs ([plan](order-service-plan.md)).
  - Done: Maven project, docker-compose Postgres, Flyway schema, order APIs.
- Olist seed: Python script that turns a sample of the Olist dataset into made-up Indian customers and INR orders.
- CI: GitHub Actions workflow that runs `./mvnw test` on every push and pull request. Later weeks add to it.

## Week 2: Return service + full docker-compose + policy loader

- Return service rules API: eligibility checks in plain Java, with reason codes.
- docker-compose runs everything (all services and databases).
- Python policy loader: loads return policies into pgvector.

## Week 3: RAG over return policies

- RAG over return policies with citations.
- Spring AI, hybrid search (keyword + vector).

## Week 4: Triage + agent

- Triage: intent, priority, routing. Handles Hinglish.
- Agent with tools (order lookup, return eligibility, policy search).
- Human approval for refunds.
- Record token usage (input and output tokens, model) for every request, so week 6 can report cost per request.

## Week 5: Evals

- Python evals: 50 test requests and 100 labelled messages.
- Add the evals to the existing CI workflow (from week 1).

## Week 6: Quality, guardrails, cost, vision, security

- Improve eval scores.
- Guardrails: PII and prompt injection.
- Cost per request, using the token usage recorded since week 4.
- Photo check with Claude vision.
- Security fixes, including moving the email out of the URL (see [Known limitations](order-service-plan.md#known-limitations)).

## Week 7: Deploy on AWS

- ECS Fargate, RDS, S3, Secrets Manager, CloudWatch.
- GitHub Actions for build and deploy.
- AWS budget alert, plus a documented teardown step so nothing is left running (and costing money) after a session.

## Week 8: MCP server

- MCP server so the assistant can be used from Claude Desktop.

## Week 9: Kubernetes

- kind + Helm.
- Probes and autoscaling.
- Prometheus + Grafana.

## Week 10: Second shop, insights, demo

- Onboard a second shop.
- Insights dashboard.
- Demo.
