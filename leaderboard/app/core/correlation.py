"""X-Correlation-Id: сквозной идентификатор запроса (Non-functional: структурные логи)."""

from __future__ import annotations

from uuid import uuid4

from fastapi import FastAPI, Request

CORRELATION_HEADER = "X-Correlation-Id"


def register_correlation_middleware(app: FastAPI) -> None:
    @app.middleware("http")
    async def correlation_id(request: Request, call_next):
        cid = request.headers.get(CORRELATION_HEADER) or uuid4().hex
        request.state.correlation_id = cid
        response = await call_next(request)
        response.headers[CORRELATION_HEADER] = cid
        return response
