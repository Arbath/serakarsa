from celery import Celery

from app.config import Settings, get_settings


def create_celery_app(settings: Settings | None = None) -> Celery:
    """Create and configure the Celery application for DB-synced relay scheduling."""
    app_settings = settings or get_settings()
    broker_url = app_settings.resolved_celery_broker_url or "redis://localhost:6379/0"
    result_backend = app_settings.resolved_celery_result_backend or broker_url

    celery_instance = Celery(
        "serakarsa_scheduler",
        broker=broker_url,
        backend=result_backend,
        include=["app.workers.scheduler_tasks"],
    )
    celery_instance.conf.update(
        timezone="UTC",
        enable_utc=True,
        task_serializer="json",
        accept_content=["json"],
        result_serializer="json",
        task_acks_late=True,
        worker_prefetch_multiplier=1,
        broker_connection_retry_on_startup=True,
        beat_schedule={
            "dispatch-due-relay-schedules": {
                "task": "app.workers.scheduler_tasks.dispatch_due_relay_schedules",
                "schedule": app_settings.scheduler_poll_interval_seconds,
            },
        },
    )
    return celery_instance


celery_app = create_celery_app()
