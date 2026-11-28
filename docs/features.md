# Features and API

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
