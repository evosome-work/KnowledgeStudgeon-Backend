"""Kafka consumer level.completed.v1: at-least-once, retry -> DLQ (Events & Kafka)."""

from __future__ import annotations

import asyncio
import json
import logging
from typing import Any

from aiokafka import AIOKafkaConsumer, AIOKafkaProducer

from ..config import Settings
from ..services.projection import EventFormatError, ProjectionService

logger = logging.getLogger("ks.leaderboard.consumer")


class LevelCompletedConsumer:
    def __init__(self, settings: Settings, projection: ProjectionService) -> None:
        self._settings = settings
        self._projection = projection
        self._consumer: AIOKafkaConsumer | None = None
        self._producer: AIOKafkaProducer | None = None
        self._task: asyncio.Task | None = None

    @property
    def running(self) -> bool:
        return self._task is not None and not self._task.done()

    def start(self) -> None:
        self._task = asyncio.create_task(self._run(), name="leaderboard-consumer")

    async def stop(self) -> None:
        if self._task is None:
            return
        self._task.cancel()
        try:
            await self._task
        except asyncio.CancelledError:
            pass
        self._task = None

    async def _run(self) -> None:
        servers = self._settings.kafka_bootstrap_servers
        self._consumer = AIOKafkaConsumer(
            self._settings.kafka_topic,
            bootstrap_servers=servers,
            group_id=self._settings.kafka_group,
            enable_auto_commit=False,
            auto_offset_reset="earliest",
        )
        self._producer = AIOKafkaProducer(bootstrap_servers=servers)
        await self._consumer.start()
        await self._producer.start()
        logger.info(
            "consumer started: topic=%s group=%s servers=%s",
            self._settings.kafka_topic,
            self._settings.kafka_group,
            servers,
        )
        try:
            async for msg in self._consumer:
                await self._handle(msg)
        finally:
            await self._producer.stop()
            await self._consumer.stop()
            logger.info("consumer stopped")

    async def _handle(self, msg: Any) -> None:
        attempts = max(1, self._settings.consumer_max_retries)
        delay = 0.5
        for attempt in range(1, attempts + 1):
            try:
                envelope = json.loads(msg.value.decode("utf-8"))
                result = await self._projection.handle(envelope)
                logger.info(
                    "event %s -> %s (partition=%s offset=%s)",
                    envelope.get("eventId") if isinstance(envelope, dict) else "?",
                    result,
                    msg.partition,
                    msg.offset,
                )
                await self._consumer.commit()
                return
            except EventFormatError as exc:
                logger.warning("malformed event at partition=%s offset=%s: %s", msg.partition, msg.offset, exc)
                await self._to_dlq(msg, f"format: {exc}")
                await self._consumer.commit()
                return
            except asyncio.CancelledError:
                raise
            except Exception as exc:
                if attempt == attempts:
                    logger.exception("event failed after %d attempts -> DLQ", attempt)
                    await self._to_dlq(msg, f"error: {exc!r}")
                    await self._consumer.commit()
                    return
                logger.warning("attempt %d/%d failed: %s; retry in %.1fs", attempt, attempts, exc, delay)
                await asyncio.sleep(delay)
                delay *= 2

    async def _to_dlq(self, msg: Any, reason: str) -> None:
        body = {
            "sourceTopic": msg.topic,
            "partition": msg.partition,
            "offset": msg.offset,
            "reason": reason,
            "raw": self._safe_raw(msg.value),
        }
        try:
            await self._producer.send_and_wait(
                self._settings.kafka_dlq_topic,
                key=msg.key,
                value=json.dumps(body, ensure_ascii=False).encode("utf-8"),
            )
        except Exception:
            logger.exception("DLQ write failed; message skipped to keep the loop alive")

    @staticmethod
    def _safe_raw(value: bytes) -> Any:
        try:
            return json.loads(value.decode("utf-8"))
        except Exception:
            return str(value)[:2048]
