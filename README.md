# LLM Evaluation and Guardrails Platform

[![Java CI](https://github.com/SaadShafi/enterprise-ai-llm-guardrails/actions/workflows/java-ci.yml/badge.svg)](https://github.com/SaadShafi/enterprise-ai-llm-guardrails/actions/workflows/java-ci.yml) [![Python CI](https://github.com/SaadShafi/enterprise-ai-llm-guardrails/actions/workflows/python-ci.yml/badge.svg)](https://github.com/SaadShafi/enterprise-ai-llm-guardrails/actions/workflows/python-ci.yml) [![CodeQL](https://github.com/SaadShafi/enterprise-ai-llm-guardrails/actions/workflows/codeql.yml/badge.svg)](https://github.com/SaadShafi/enterprise-ai-llm-guardrails/actions/workflows/codeql.yml) ![License](https://img.shields.io/badge/license-Apache--2.0-blue) ![Java](https://img.shields.io/badge/Java-21-orange) ![Python](https://img.shields.io/badge/Python-3.12-blue)

> **Project 10 of 16** in [**Enterprise AI Lab**](https://github.com/SaadShafi/enterprise-ai-lab): open-source, production-grade AI in Java + Python.
> Category: **LLM** - Lead language: **Both**

A gateway every LLM call passes through (PII redaction, prompt-injection filters, budgets, audit) plus an evaluation harness that gates CI.

## What's implemented

### Java guardrail gateway (`domain/guard`)
A **Chain of Responsibility** that every prompt and every model output passes through:

- **PII redaction**: emails, Pakistani mobile numbers, CNICs, IBANs and Luhn-valid card numbers become typed placeholders, and every finding is recorded
- **Prompt-injection detection**: weighted heuristics for instruction override, system-prompt extraction, role hijacking ("you are now..."), jailbreak personas, encoded payloads and markdown-image data exfiltration
- **Token budgets**: per-client daily token budgets with a size-based token estimate
- **Rate limiting**: a thread-safe token-bucket limiter per client
- **Output checks**: blocks responses that leak the system prompt or contain unredacted PII
- **Decision**: ALLOW / REDACT / BLOCK, with reasons and an audit log of every decision

### Python evaluation harness (`evaluation/`)
- **Red-team suite**: a bundled set of attack and benign prompts. It measures the **attack detection rate** and the **false-positive rate** of the guard
- **Output quality metrics**: groundedness (share of answer sentences supported by the retrieved context), a toxicity lexicon score and an unsupported-number check (a hallucination signal)
- **CI quality gate**: `python -m guardrails.evaluation.gate` exits non-zero when detection drops below 90% or false positives rise above 10%. The gate runs in GitHub Actions

## API

| Method | Path | Service | Purpose |
| --- | --- | --- | --- |
| POST | `/api/v1/guardrails/input` | Java | Check and redact a prompt before it reaches any LLM |
| POST | `/api/v1/guardrails/output` | Java | Check a model response before it reaches the user |
| POST | `/v1/guard/check` | Python | Same input checks, for offline evaluation |
| POST | `/v1/evaluate/output` | Python | Groundedness, toxicity and hallucination signals |
| GET | `/v1/evaluate/red-team` | Python | Detection rate and false-positive rate on the red-team suite |


## Architecture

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

| | Java (enterprise) | Python (AI) |
| --- | --- | --- |
| Role | Guardrail gateway: PII redaction, prompt-injection filter, rate limiting<br/>Token budgets, cost tracking and audit log | Evaluation harness: hallucination, relevance, toxicity, regression tests<br/>Quality dashboards |
| Framework | Spring Boot 3, Java 21 | FastAPI, Python 3.12 |
| Architecture | Hexagonal (ports and adapters), enforced by ArchUnit | Clean architecture |

**Target stack:** Spring Cloud Gateway, Spring AI, Resilience4j, Redis, PostgreSQL, DeepEval / RAGAS, Promptfoo, Presidio, OpenTelemetry

**Design patterns:** API Gateway, Proxy, Chain of Responsibility (guardrail filters), Decorator, Circuit Breaker, Strategy (provider routing)

**System design:** Gateway or sidecar that every LLM project in the series routes through; evaluation runs in CI as a quality gate.

**Big data:** Not needed: logs go to the observability stack.

## Quick start

```bash
git clone https://github.com/SaadShafi/enterprise-ai-llm-guardrails.git && cd enterprise-ai-llm-guardrails

# Python model service
cd python && uv sync && uv run pytest
ML_ENVIRONMENT=dev uv run uvicorn guardrails.main:app --reload   # http://localhost:8000/docs

# Java enterprise service (new terminal)
cd java && ./gradlew test bootRun                                  # http://localhost:8080

# Or the whole stack
cp .env.example .env && docker compose up --build
```

## Security

Security is a prerequisite here, not an afterthought:

- OAuth2/OIDC JWT with the `ai.analyze` scope, deny-by-default authorisation
- Validation at every boundary, request size limits, no internal errors leaked
- Service-to-service token (constant-time check); the service refuses to start without secrets outside dev
- Fail-safe circuit breaker: a model outage routes cases to manual review, never auto-approves
- Masked identifiers in the audit trail; non-root, minimal container images
- CodeQL, Dependabot, dependency review and pip-audit on every change

Project focus: OWASP Top 10 for LLM Applications coverage matrix; Prompt-injection and data-leak defences; Cost and token limits.
See the [threat model](docs/security/threat-model.md) and [SECURITY.md](SECURITY.md).

## Tutorial

A step-by-step tutorial lives in [`docs/`](docs/index.md) (MkDocs Material):
[setup](docs/tutorial/01-setup.md) - [architecture](docs/tutorial/02-architecture.md) -
[Python service](docs/tutorial/03-python-model-service.md) - [Java service](docs/tutorial/04-java-service.md) -
[security](docs/tutorial/05-security.md) - [deploy and extend](docs/tutorial/06-deploy-and-extend.md)

```bash
pip install mkdocs-material && mkdocs serve   # http://localhost:8000
```

## Repository layout

```text
java/      Spring Boot service (domain, application, adapter, config)
python/    FastAPI model service (domain, application, adapters)
docs/      Tutorial, system design, ADRs, threat model, model card, roadmap
.github/   CI (Java, Python, CodeQL, docs, dependency review), Dependabot, templates
```

## Contributing

Contributions are welcome. See [CONTRIBUTING.md](CONTRIBUTING.md) and the [Code of Conduct](CODE_OF_CONDUCT.md).

## License

[Apache License 2.0](LICENSE). Built by [Muhammad Saad Shafi](https://saadshafi.com) as part of [Enterprise AI Lab](https://github.com/SaadShafi/enterprise-ai-lab).
