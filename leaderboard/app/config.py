"""Конфигурация leaderboard-service. Переменные — см. .env.example / docker-compose.yml."""

from functools import lru_cache

from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    model_config = SettingsConfigDict(env_file=(".env", "../.env"), extra="ignore")

    port: int = 8082

    # Postgres (та же база, что у player-session-service; своя схема leaderboard — Q-3)
    postgres_host: str = "localhost"
    postgres_port: int = 5432
    postgres_db: str = "knowledgestudgeon"
    postgres_user: str = "ks"
    postgres_password: str = "ks"

    # Redis — проекция лидерборда (lb:global ZSET, lb:player:{id} HASH)
    redis_url: str = "redis://localhost:6379/0"

    # Kafka — consumer событий player-session-service
    kafka_bootstrap_servers: str = "localhost:9092"
    kafka_topic: str = "level.completed.v1"
    kafka_group: str = "leaderboard-service"
    kafka_dlq_topic: str = "dlq.v1"
    consumer_max_retries: int = 3

    # JWT — общий RS256-ключ с player-session-service (ADR-001/ADR-011)
    jwt_public_key_path: str = "keys/jwt-public.pem"
    jwt_issuer: str = "ks-auth"
    jwt_audience: str = "ks-api"

    @property
    def dsn(self) -> str:
        return (
            f"postgresql://{self.postgres_user}:{self.postgres_password}"
            f"@{self.postgres_host}:{self.postgres_port}/{self.postgres_db}"
        )


@lru_cache
def get_settings() -> Settings:
    return Settings()
