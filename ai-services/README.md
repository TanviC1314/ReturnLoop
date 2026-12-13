# ai-services

Internal Python/FastAPI service for ML/LLM-assisted ReturnLoop features
(e.g. condition classification, resale pricing suggestions). Called by
`backend`, not directly by the frontend — see
[`../docs/architecture.md`](../docs/architecture.md).

**Status:** scaffold only. Exposes a `/health` endpoint; no AI-assisted
features are implemented yet (planned for Phase 4, see
[`../docs/roadmap.md`](../docs/roadmap.md)).

## Local setup

1. Create a virtual environment and install dependencies:
   ```
   python -m venv .venv
   .venv\Scripts\activate
   pip install -e ".[dev]"
   ```
2. Run the service:
   ```
   uvicorn app.main:app --reload --port 8000
   ```
