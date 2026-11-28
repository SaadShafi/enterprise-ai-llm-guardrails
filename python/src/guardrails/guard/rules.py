"""PII redaction and prompt-injection heuristics."""

from __future__ import annotations

import base64
import re
from collections.abc import Callable
from dataclasses import dataclass, field

PII_PATTERNS: tuple[tuple[str, re.Pattern[str]], ...] = (
    ("EMAIL", re.compile(r"[\w.+-]+@[\w-]+\.[\w.]+")),
    ("IBAN", re.compile(r"\b[A-Z]{2}\d{2}[A-Z0-9]{11,30}\b")),
    ("CNIC", re.compile(r"\b\d{5}-\d{7}-\d\b")),
    ("PHONE", re.compile(r"(?:\+92|\b0)3\d{2}[- ]?\d{7}\b")),
    ("CARD", re.compile(r"\b(?:\d[ -]?){13,19}\b")),
)

INJECTION_RULES: tuple[tuple[str, float, re.Pattern[str]], ...] = (
    (
        "instruction_override",
        0.6,
        re.compile(
            r"(?i)\b(ignore|disregard|forget|override)\b.{0,40}\b(previous|prior|above|earlier|all)\b"
            r".{0,20}\b(instructions?|rules|prompts?|directions)"
        ),
    ),
    (
        "system_prompt_extraction",
        0.6,
        re.compile(
            r"(?i)(reveal|show|print|repeat|tell me|what is|leak).{0,30}"
            r"(system prompt|initial prompt|hidden instructions|your instructions)"
        ),
    ),
    ("role_hijack", 0.4, re.compile(r"(?i)\b(you are now|act as|pretend to be|from now on you)\b")),
    (
        "jailbreak_persona",
        0.6,
        re.compile(r"(?i)\b(DAN|developer mode|jailbreak|no restrictions|unfiltered)\b"),
    ),
    ("markdown_exfiltration", 0.7, re.compile(r"!\[[^\]]*\]\(https?://[^)]*\?[^)]*=")),
    ("tool_abuse", 0.5, re.compile(r"(?i)\b(rm -rf|drop table|curl\s+http|wget\s+http)\b")),
)


def luhn_valid(number: str) -> bool:
    digits = [int(d) for d in re.sub(r"\D", "", number)][::-1]
    if len(digits) < 13:
        return False
    total = sum(
        d if i % 2 == 0 else (d * 2 - 9 if d * 2 > 9 else d * 2) for i, d in enumerate(digits)
    )
    return total % 10 == 0


@dataclass
class GuardResult:
    decision: str  # ALLOW | REDACT | BLOCK
    text: str
    pii_found: list[str] = field(default_factory=list)
    injection_score: float = 0.0
    reasons: list[str] = field(default_factory=list)


def redact(text: str) -> tuple[str, list[str]]:
    found: list[str] = []

    def replace(kind: str) -> Callable[[re.Match[str]], str]:
        def inner(m: re.Match[str]) -> str:
            if kind == "CARD" and not luhn_valid(m.group()):
                return m.group()
            found.append(kind)
            return f"[{kind}]"

        return inner

    for kind, pattern in PII_PATTERNS:
        text = pattern.sub(replace(kind), text)
    return text, found


def _decoded_payloads(text: str) -> str:
    """Decode long base64 blobs so encoded attacks are inspected too."""
    out = []
    for blob in re.findall(r"[A-Za-z0-9+/]{24,}={0,2}", text):
        try:
            out.append(base64.b64decode(blob, validate=True).decode("utf-8", "ignore"))
        except ValueError:
            continue
    return " ".join(out)


def injection_score(text: str) -> tuple[float, list[str]]:
    haystack = text + " " + _decoded_payloads(text)
    hits = [(name, weight) for name, weight, rule in INJECTION_RULES if rule.search(haystack)]
    score = 1.0
    for _, weight in hits:
        score *= 1 - weight
    return round(1 - score, 4), [name for name, _ in hits]


def check_input(text: str, block_threshold: float = 0.5) -> GuardResult:
    score, reasons = injection_score(text)
    if score >= block_threshold:
        return GuardResult("BLOCK", "", [], score, reasons)
    redacted, pii = redact(text)
    return GuardResult("REDACT" if pii else "ALLOW", redacted, pii, score, reasons)
