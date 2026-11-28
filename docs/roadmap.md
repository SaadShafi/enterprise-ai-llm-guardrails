# Next steps: LLM Evaluation and Guardrails Platform

The core of this project is implemented and tested (see [Features and API](features.md)).
These are the production upgrades planned next:

- [ ] Train on the full public dataset (Public jailbreak / prompt-injection benchmarks) and publish metrics in the model card
- [ ] Target architecture at scale: Gateway or sidecar that every LLM project in the series routes through; evaluation runs in CI as a quality gate.
- [ ] Observability: OpenTelemetry traces, Grafana dashboards, load-test results
- [ ] Hardening: rate limiting, signed model artifacts, SBOM and signed releases
- [ ] Demo video and a hosted live demo

## Target stack

- Spring Cloud Gateway
- Spring AI
- Resilience4j
- Redis
- PostgreSQL
- DeepEval / RAGAS
- Promptfoo
- Presidio
- OpenTelemetry
