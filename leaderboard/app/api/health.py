"""Health-эндпоинты в стиле Actuator — единые хелсчеки compose для обоих сервисов."""

from __future__ import annotations

from fastapi import APIRouter, Request
from fastapi.responses import JSONResponse

router = APIRouter(tags=["health"])


def _component(ok: bool) -> dict[str, str]:
    return {"status": "UP" if ok else "DOWN"}


@router.get("/actuator/health/liveness")
async def liveness() -> dict[str, str]:
    return {"status": "UP"}


@router.get("/actuator/health/readiness")
async def readiness(request: Request) -> JSONResponse:
    db_ok = await request.app.state.db.ping()
    redis_ok = await request.app.state.cache.ping()
    state = "UP" if db_ok and redis_ok else "DOWN"
    payload = {
        "status": state,
        "components": {
            "db": _component(db_ok),
            "redis": _component(redis_ok),
            "kafka-consumer": _component(bool(getattr(request.app.state, "consumer", None)
                                             and request.app.state.consumer.running)),
        },
    }
    return JSONResponse(status_code=200 if state == "UP" else 503, content=payload)


@router.get("/actuator/health")
async def health(request: Request) -> JSONResponse:
    return await readiness(request)
