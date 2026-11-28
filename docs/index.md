# LLM Evaluation and Guardrails Platform

**Project 10 of 16 in [Enterprise AI Lab](https://github.com/SaadShafi/enterprise-ai-lab)** - LLM - lead language: **Both**

A gateway every LLM call passes through (PII redaction, prompt-injection filters, budgets, audit) plus an evaluation harness that gates CI.

## What you will build

**Java**

- Guardrail gateway: PII redaction, prompt-injection filter, rate limiting
- Token budgets, cost tracking and audit log

**Python**

- Evaluation harness: hallucination, relevance, toxicity, regression tests
- Quality dashboards

## Architecture at a glance

```mermaid
flowchart LR
    client["Client / upstream system"] -->|HTTPS + OAuth2 JWT| api
    subgraph java["Java 21 - Spring Boot (hexagonal)"]
        api["REST adapter<br/>/api/v1/checks"] --> uc["Use case<br/>GuardrailService"]
        uc --> policy["RiskPolicy<br/>(domain)"]
        uc --> audit["Audit adapter<br/>(masked)"]
        uc --> mlc["ML client adapter<br/>circuit breaker"]
    end
    subgraph py["Python 3.12 - FastAPI (clean architecture)"]
        ep["/v1/predict<br/>service token"] --> svc["PredictionService"] --> strat["ModelStrategy<br/>baseline, then trained model"]
    end
    mlc -->|REST, X-Service-Token| ep
```

Start with the [tutorial](tutorial/01-setup.md).
