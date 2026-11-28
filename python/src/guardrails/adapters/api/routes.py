"""Guard and evaluation endpoints."""

from __future__ import annotations

from dataclasses import asdict

from fastapi import APIRouter
from pydantic import BaseModel, ConfigDict, Field

from guardrails.evaluation.output_metrics import evaluate_output
from guardrails.evaluation.red_team import run
from guardrails.guard.rules import check_input


class PromptIn(BaseModel):
    model_config = ConfigDict(extra="forbid")

    prompt: str = Field(min_length=1, max_length=20_000)


class OutputIn(BaseModel):
    model_config = ConfigDict(extra="forbid")

    answer: str = Field(min_length=1, max_length=20_000)
    context: str = Field(max_length=200_000)


def build_router() -> APIRouter:
    router = APIRouter(prefix="/v1")

    @router.post("/guard/check")
    def guard(body: PromptIn) -> dict[str, object]:
        return asdict(check_input(body.prompt))

    @router.post("/evaluate/output")
    def output(body: OutputIn) -> dict[str, object]:
        return asdict(evaluate_output(body.answer, body.context))

    @router.get("/evaluate/red-team")
    def red_team() -> dict[str, float]:
        report = run()
        return {
            "detection_rate": report.detection_rate,
            "false_positive_rate": report.false_positive_rate,
        }

    return router
