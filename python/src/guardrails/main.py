"""ASGI entry point: `uvicorn guardrails.main:app`."""

from guardrails.adapters.api.app import create_app

app = create_app()
