"""ReturnLoop AI services — application entry point.

Scaffold only: exposes a health check so the service and its wiring to the
backend can be verified. No ML/LLM-assisted features are implemented yet
(see ../../docs/roadmap.md, Phase 4).
"""

from fastapi import FastAPI

app = FastAPI(title="ReturnLoop AI Services")


@app.get("/health")
def health() -> dict[str, str]:
    return {"status": "ok"}
