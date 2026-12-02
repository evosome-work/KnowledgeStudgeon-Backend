"""GET /api/v1/leaderboard (Scoring & Leaderboard)."""

from __future__ import annotations

from fastapi import APIRouter, Query, Request

from ..models.schemas import LeaderboardResponse

router = APIRouter(tags=["leaderboard"])


@router.get(
    "/api/v1/leaderboard",
    response_model=LeaderboardResponse,
    responses={
        400: {"description": "VALIDATION_ERROR — top вне диапазона 1–100"},
        401: {"description": "INVALID_TOKEN — include-me=true без валидногоBearer-токена"},
        503: {"description": "SERVICE_UNAVAILABLE — Redis-проекция недоступна"},
    },
)
async def get_leaderboard(
    request: Request,
    top: int = Query(10, ge=1, le=100, description="Количество записей (default 10, max 100)"),
    include_me: bool = Query(
        False,
        alias="include-me",
        description="Добавить блок me; требует Authorization: Bearer <access>",
    ),
) -> LeaderboardResponse:
    principal = None
    if include_me:
        # include-me=true без валидного токена -> 401 (verify_required бросит ApiError)
        principal = request.app.state.verifier.verify_required(request.headers.get("Authorization"))
    result = await request.app.state.leaderboard.get(top=top, include_me=include_me, principal=principal)
    return LeaderboardResponse(**result)
