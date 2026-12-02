"""Ошибки в формате ApiError эпика (API Conventions), единый для обоих сервисов."""

from __future__ import annotations

import logging
from typing import Any

from fastapi import FastAPI, Request, status
from fastapi.exceptions import RequestValidationError
from fastapi.responses import JSONResponse

logger = logging.getLogger("ks.leaderboard.errors")


class ApiError(Exception):
    """Приложение/инфраструктура -> {title,status,code,detail,suggestions?}."""

    def __init__(
        self,
        status_code: int,
        code: str,
        title: str,
        detail: str | None = None,
        suggestions: list[str] | None = None,
    ) -> None:
        super().__init__(title)
        self.status_code = status_code
        self.code = code
        self.title = title
        self.detail = detail
        self.suggestions = suggestions

    def to_body(self) -> dict[str, Any]:
        body: dict[str, Any] = {
            "title": self.title,
            "status": self.status_code,
            "code": self.code,
        }
        if self.detail:
            body["detail"] = self.detail
        if self.suggestions:
            body["suggestions"] = self.suggestions
        return body

    @classmethod
    def invalid_token(cls, detail: str = "Provide Authorization: Bearer <access> header") -> ApiError:
        return cls(
            status.HTTP_401_UNAUTHORIZED,
            "INVALID_TOKEN",
            "Invalid or missing token",
            detail,
        )

    @classmethod
    def validation(cls, detail: str) -> ApiError:
        return cls(
            status.HTTP_400_BAD_REQUEST,
            "VALIDATION_ERROR",
            "Request validation failed",
            detail,
        )

    @classmethod
    def unavailable(cls, detail: str) -> ApiError:
        return cls(
            status.HTTP_503_SERVICE_UNAVAILABLE,
            "SERVICE_UNAVAILABLE",
            "Leaderboard is temporarily unavailable",
            detail,
        )

    @classmethod
    def internal(cls) -> ApiError:
        return cls(
            status.HTTP_500_INTERNAL_SERVER_ERROR,
            "INTERNAL_ERROR",
            "Internal server error",
            "Unexpected error, retry later",
        )


def register_exception_handlers(app: FastAPI) -> None:
    @app.exception_handler(ApiError)
    async def api_error_handler(request: Request, exc: ApiError) -> JSONResponse:
        return JSONResponse(status_code=exc.status_code, content=exc.to_body())

    @app.exception_handler(RequestValidationError)
    async def validation_handler(request: Request, exc: RequestValidationError) -> JSONResponse:
        errors = exc.errors()
        first = errors[0] if errors else {}
        loc = ".".join(str(part) for part in first.get("loc", []) if part not in ("query", "path", "body"))
        detail = f"{loc}: {first.get('msg', 'invalid value')}" if loc else str(first.get("msg", "invalid request"))
        err = ApiError.validation(detail)
        return JSONResponse(status_code=err.status_code, content=err.to_body())

    @app.exception_handler(Exception)
    async def unhandled_handler(request: Request, exc: Exception) -> JSONResponse:
        logger.exception("unhandled error on %s %s", request.method, request.url.path)
        err = ApiError.internal()
        return JSONResponse(status_code=err.status_code, content=err.to_body())
