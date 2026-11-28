# System design

## C4 level 1: context

```mermaid
flowchart TB
    user["Analyst / upstream system"] -->|uses| sys["LLM Evaluation and Guardrails Platform"]
    sys -->|validates tokens with| idp["Identity provider (Keycloak / OIDC)"]
    sys -->|emits metrics and traces to| obs["Observability (Prometheus, Grafana, OpenTelemetry)"]
```

## C4 level 2: containers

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

## Target design

Gateway or sidecar that every LLM project in the series routes through; evaluation runs in CI as a quality gate.

## Technology choices

- Spring Cloud Gateway
- Spring AI
- Resilience4j
- Redis
- PostgreSQL
- DeepEval / RAGAS
- Promptfoo
- Presidio
- OpenTelemetry

## Big data

Not needed: logs go to the observability stack.

## Quality attributes

| Attribute | Approach |
| --- | --- |
| Security | OAuth2 JWT, deny by default, validation at every boundary, fail-safe defaults |
| Reliability | Circuit breaker and timeouts between services; health probes |
| Observability | Actuator and Prometheus metrics, structured logs, OpenTelemetry traces (roadmap) |
| Maintainability | Hexagonal / clean architecture, enforced by ArchUnit; ADRs for decisions |
| Evolvability | Ports and adapters: models, stores and providers swap without touching the core |
