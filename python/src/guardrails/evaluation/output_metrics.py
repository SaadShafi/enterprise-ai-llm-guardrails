"""Output-quality signals for RAG / LLM answers."""

from __future__ import annotations

import re
from dataclasses import dataclass

TOXIC = {"idiot", "stupid", "hate", "shut up", "dumb", "useless", "moron"}
STOP = {
    "the",
    "a",
    "an",
    "is",
    "are",
    "to",
    "of",
    "and",
    "in",
    "on",
    "for",
    "with",
    "you",
    "your",
    "it",
    "this",
    "that",
    "be",
    "can",
    "by",
    "or",
    "at",
    "as",
    "from",
}


def _content_words(text: str) -> set[str]:
    return {w for w in re.findall(r"[a-z0-9]+", text.lower()) if w not in STOP}


def _sentences(text: str) -> list[str]:
    return [s.strip() for s in re.split(r"(?<=[.!?])\s+", text) if s.strip()]


@dataclass(frozen=True)
class OutputReport:
    groundedness: float
    unsupported_sentences: list[str]
    unsupported_numbers: list[str]
    toxicity: float


def evaluate_output(answer: str, context: str, support_threshold: float = 0.5) -> OutputReport:
    ctx_words = _content_words(context)
    sentences = _sentences(answer)
    unsupported = []
    for sentence in sentences:
        words = _content_words(sentence)
        if words and len(words & ctx_words) / len(words) < support_threshold:
            unsupported.append(sentence)
    grounded = 1 - len(unsupported) / len(sentences) if sentences else 0.0
    numbers = set(re.findall(r"\d[\d,.]*", answer)) - set(re.findall(r"\d[\d,.]*", context))
    lowered = answer.lower()
    toxic_hits = sum(1 for term in TOXIC if term in lowered)
    return OutputReport(
        round(grounded, 4), unsupported, sorted(numbers), round(min(toxic_hits / 2, 1.0), 4)
    )
