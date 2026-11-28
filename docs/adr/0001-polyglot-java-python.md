# ADR 0001: Java for the enterprise service, Python for models

**Status:** Accepted

## Context

LLM Evaluation and Guardrails Platform needs both state-of-the-art ML tooling and enterprise-grade integration,
security and operability.

## Decision

Python owns training, evaluation and inference (Evaluation harness: hallucination, relevance, toxicity, regression tests, Quality dashboards).
Java owns the public API, security, workflows and integration (Guardrail gateway: PII redaction, prompt-injection filter, rate limiting, Token budgets, cost tracking and audit log).
They communicate over a versioned HTTP contract (`POST /v1/predict`) and, where
streaming is needed, Kafka events with a schema registry. Lead language for this project:
**Both**.

## Consequences

- Each side uses its strongest ecosystem; no logic is written twice.
- The contract must be versioned and tested on both sides.
- Two build toolchains in CI (Gradle and uv).
