import asyncio
import logging
from collections.abc import Callable
from datetime import UTC, datetime
from typing import Any

from app.config import Settings, get_settings
from app.database import create_db_engine, create_session_factory
from app.domain.iot_device import (
    DeviceRelaySchedulerRecord,
    DeviceSchedulerRepositoryProtocol,
    MqttPublisherProtocol,
)
from app.services.repositories.iot_device_repository import SQLAlchemyDeviceSchedulerRepository
from app.utils.scheduler import format_relay_mqtt_payload
from app.workers.celery_app import celery_app
from app.workers.mqtt import publish_mqtt_once

logger = logging.getLogger(__name__)


async def dispatch_due_schedules_once(
    scheduler_repo: DeviceSchedulerRepositoryProtocol,
    enqueue_fn: Callable[[DeviceRelaySchedulerRecord], None],
    *,
    now: datetime | None = None,
    limit: int = 100,
) -> int:
    """Sync missing `next_run_at`, atomically claim due schedules, and enqueue execution."""
    current = (now or datetime.now(UTC)).astimezone(UTC)
    synced = await scheduler_repo.sync_missing_next_runs(current)
    if synced:
        logger.info("Synchronized next_run_at for %d enabled relay schedules", synced)

    due_schedules = await scheduler_repo.claim_due_schedules(current, limit=limit)
    for schedule in due_schedules:
        enqueue_fn(schedule)
    if due_schedules:
        logger.info("Dispatched %d due relay schedule(s)", len(due_schedules))
    return len(due_schedules)


async def execute_relay_schedule_once(
    publisher: MqttPublisherProtocol,
    *,
    device_id: str,
    relays: list[str],
    status: str,
    duration: int | None,
) -> str:
    """Build and publish the MQTT relay command for a triggered schedule."""
    topic = f"device/{device_id}/relay/command"
    payload = format_relay_mqtt_payload(relays, status, duration)
    await publisher.publish(topic, payload)
    logger.info("Executed relay schedule on topic %s: %r", topic, payload)
    return payload


async def _run_dispatch_from_db(settings: Settings) -> int:
    if not settings.async_database_url:
        logger.warning("DATABASE_URL is not configured; skipping relay schedule dispatch")
        return 0

    engine = create_db_engine(settings.async_database_url)
    session_factory = create_session_factory(engine)
    try:
        async with session_factory() as session:
            repo = SQLAlchemyDeviceSchedulerRepository(session)
            return await dispatch_due_schedules_once(
                repo,
                enqueue_fn=_enqueue_celery_execution,
            )
    finally:
        await engine.dispose()


def _enqueue_celery_execution(schedule: DeviceRelaySchedulerRecord) -> None:
    execute_relay_schedule.delay(
        scheduler_id=str(schedule.id),
        device_id=str(schedule.device_id),
        relays=list(schedule.relay),
        status=schedule.status,
        duration=schedule.duration,
    )


@celery_app.task(  # type: ignore[untyped-decorator]
    name="app.workers.scheduler_tasks.dispatch_due_relay_schedules"
)
def dispatch_due_relay_schedules() -> int:
    """Celery Beat periodic task polling PostgreSQL for due relay schedules."""
    settings = get_settings()
    return asyncio.run(_run_dispatch_from_db(settings))


@celery_app.task(  # type: ignore[untyped-decorator]
    name="app.workers.scheduler_tasks.execute_relay_schedule",
    autoretry_for=(Exception,),
    retry_backoff=True,
    retry_backoff_max=60,
    max_retries=3,
)
def execute_relay_schedule(
    *,
    scheduler_id: str,
    device_id: str,
    relays: list[str],
    status: str,
    duration: int | None = None,
) -> dict[str, Any]:
    """Celery worker task that publishes a scheduled relay command over MQTT WSS."""
    settings = get_settings()
    topic = f"device/{device_id}/relay/command"
    payload = format_relay_mqtt_payload(relays, status, duration)
    asyncio.run(publish_mqtt_once(settings, topic, payload))
    logger.info(
        "Published scheduled relay command (scheduler=%s, device=%s, topic=%s)",
        scheduler_id,
        device_id,
        topic,
    )
    return {"scheduler_id": scheduler_id, "topic": topic, "payload": payload}
