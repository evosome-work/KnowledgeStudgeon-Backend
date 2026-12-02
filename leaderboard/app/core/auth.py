"""Валидация access-токена: тот же RS256-ключ и claims, что у player-session-service."""

from __future__ import annotations

import logging
from dataclasses import dataclass
from uuid import UUID

import jwt

from ..config import Settings
from .errors import ApiError

logger = logging.getLogger("ks.leaderboard.auth")


@dataclass(frozen=True)
class PlayerPrincipal:
    player_id: UUID
    nickname: str | None = None


class JwtVerifier:
    """Публичный ключ читается лениво: Java-сервис генерирует пару при первом старте."""

    def __init__(self, settings: Settings) -> None:
        self._settings = settings
        self._key: str | None = None

    def _load_key(self) -> str | None:
        if self._key is None:
            try:
                with open(self._settings.jwt_public_key_path, encoding="ascii") as fh:
                    self._key = fh.read()
            except OSError:
                logger.warning("JWT public key not found at %s", self._settings.jwt_public_key_path)
        return self._key

    def verify_optional(self, authorization: str | None) -> PlayerPrincipal | None:
        """Нет заголовка / невалидный токен -> None. Публичное чтение не требует токена."""
        if not authorization or not authorization.lower().startswith("bearer "):
            return None
        token = authorization[len("bearer "):].strip()
        key = self._load_key()
        if key is None:
            return None
        try:
            claims = jwt.decode(
                token,
                key,
                algorithms=["RS256"],
                issuer=self._settings.jwt_issuer,
                audience=self._settings.jwt_audience,
                options={"require": ["exp", "sub"]},
            )
            return PlayerPrincipal(UUID(claims["sub"]), claims.get("nickname"))
        except (jwt.InvalidTokenError, KeyError, ValueError) as exc:
            logger.info("rejected access token: %s", type(exc).__name__)
            return None

    def verify_required(self, authorization: str | None) -> PlayerPrincipal:
        """include-me=true: без валидного токена -> 401 INVALID_TOKEN."""
        principal = self.verify_optional(authorization)
        if principal is None:
            raise ApiError.invalid_token()
        return principal
