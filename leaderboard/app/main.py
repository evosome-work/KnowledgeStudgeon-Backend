"""leaderboard-service: FastAPI-приложение (Epic 001, второй микросервис).

Читатели: GET /api/v1/leaderboard. Писатель: Kafka consumer level.completed.v1.
Хранилище: Postgres read-model (источник истины) + Redis-проекция (ADR-006/007).
"""

from __future__ import annotations

import logging
from contextlib import asynccontextmanager

from fastapi import FastAPI

from .api import health as health_api
from .api import leaderboard as leaderboard_api
from .cache.redis_store import LeaderboardCache
from .config import Settings, get_settings
from .core.auth import JwtVerifier
from .core.correlation import register_correlation_middleware
from .core.errors import register_exception_handlers
from .db.database import Database
from .services.leaderboard import LeaderboardQueryService
from .services.projection import ProjectionService

logger = logging.getLogger("ks.leaderboard")


def create_app(
    settings: Settings | None = None,
    *,
    db: Database | None = None,
    cache: LeaderboardCache | None = None,
    verifier: JwtVerifier | None = None,
    start_consumer: bool | None = None,
) -> FastAPI:
    settings = settings or get_settings()

    @asynccontextmanager
    async def lifespan(app: FastAPI):
        own_infra = db is None or cache is None
        app.state.db = db or await Database.create(settings.dsn)
        app.state.cache = cache or LeaderboardCache(settings.redis_url)
        app.state.verifier = verifier or JwtVerifier(settings)
        app.state.projection = ProjectionService(app.state.db, app.state.cache)
        app.state.leaderboard = LeaderboardQueryService(app.state.db, app.state.cache)

        if own_infra:
            await app.state.db.init_schema()

        consumer = None
        if (start_consumer if start_consumer is not None else own_infra):
            # Ленивый импорт: aiokafka нужен только рантайму, не тестам.
            from .consumer.kafka_consumer import LevelCompletedConsumer

            consumer = LevelCompletedConsumer(settings, app.state.projection)
            consumer.start()
        app.state.consumer = consumer

        logger.info("leaderboard-service up: port=%s kafka=%s redis=%s",
                    settings.port, settings.kafka_topic, settings.redis_url)
        yield

        if consumer is not None:
            await consumer.stop()
        if own_infra:
            await app.state.cache.aclose()
            await app.state.db.close()

    app = FastAPI(
        title="KnowledgeStudgeon leaderboard-service",
        version="1.0.0",
        description="Таблица лидеров Epic 001: read-model из Kafka-событий level.completed.",
        lifespan=lifespan,
    )
    register_correlation_middleware(app)
    register_exception_handlers(app)
    app.include_router(leaderboard_api.router)
    app.include_router(health_api.router)
    return app


app = create_app()


def main() -> None:
    import uvicorn

    logging.basicConfig(
        level=logging.INFO,
        format='{"ts":"%(asctime)s","level":"%(levelname)s","logger":"%(name)s","msg":"%(message)s"}',
    )
    settings = get_settings()
    uvicorn.run("app.main:app", host="0.0.0.0", port=settings.port)


if __name__ == "__main__":
    main()
