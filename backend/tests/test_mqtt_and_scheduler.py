from datetime import UTC, datetime, time, timedelta

from app.config import Settings
from app.domain.iot_device import DeviceRelaySchedulerRecord, MqttMessageEvent
from app.models.enums import EnumDays, RelayStatus
from app.models.iot_device import DeviceRelayCommand, DeviceRelaySchedulerCreate
from app.utils.scheduler import (
    compute_next_run_after_execution,
    compute_next_run_at,
    format_relay_mqtt_payload,
)
from app.utils.uuid import generate_uuid7
from app.workers.celery_app import create_celery_app
from app.workers.mqtt import (
    MqttBroadcaster,
    build_mqtt_client,
    parse_relay_telemetry,
    process_mqtt_message,
)
from app.workers.scheduler_tasks import (
    dispatch_due_schedules_once,
    execute_relay_schedule_once,
)
from tests.fakes.iot_device import FakeDeviceSchedulerRepository, FakeMqttPublisher

# ------------------------------------------------------------------
# MQTT Payload & Telemetry Parsing
# ------------------------------------------------------------------


def test_relay_command_mqtt_payload_formatting() -> None:
    cmd_no_dur = DeviceRelayCommand(relay=["R1", "R2"], status=RelayStatus.ON)
    assert cmd_no_dur.to_mqtt_payload() == "R1=ON\nR2=ON\n"

    cmd_with_dur = DeviceRelayCommand(relay=["R1", "R2"], status=RelayStatus.ON, duration=10)
    assert cmd_with_dur.to_mqtt_payload() == "R1=ON\nR1_D=10\nR2=ON\nR2_D=10\n"

    assert format_relay_mqtt_payload(["R1"], "off", 5) == "R1=OFF\nR1_D=5\n"


def test_parse_relay_telemetry_filters_valid_relays() -> None:
    raw = """
    OK:RELAY
    r1=on
    R1_D=10
    R2 = OFF
    r4 = off
    LONGKEY=ON
    R3=INVALID
    no_equals_line
    """
    assert parse_relay_telemetry(raw) == {"R1": "ON", "R2": "OFF", "R4": "OFF"}


async def test_process_mqtt_message_broadcasts_and_drops_overflow() -> None:
    broadcaster = MqttBroadcaster(max_queue_size=2)
    q = broadcaster.subscribe()

    await process_mqtt_message("t/1", "m1", session_factory=None, broadcaster=broadcaster)
    await process_mqtt_message("t/2", "m2", session_factory=None, broadcaster=broadcaster)
    await process_mqtt_message("t/3", "m3", session_factory=None, broadcaster=broadcaster)

    assert q.get_nowait() == MqttMessageEvent(topic="t/2", payload="m2")
    assert q.get_nowait() == MqttMessageEvent(topic="t/3", payload="m3")
    broadcaster.unsubscribe(q)


async def test_build_mqtt_client_defaults_to_mosquitto_wss() -> None:
    settings = Settings(
        mqtt_host="mqtt.example.com",
        mqtt_port=443,
        mqtt_user="root",
        mqtt_password="secret",
    )
    client = build_mqtt_client(settings)
    assert client._client._transport == "websockets"
    assert client._client._websocket_path == "/mqtt"
    assert client._client._ssl is True


# ------------------------------------------------------------------
# UTC Scheduler Math & One-Shot Behavior
# ------------------------------------------------------------------


def test_compute_next_run_at_utc_cases() -> None:
    # Saturday 2026-11-07 07:00 UTC
    now = datetime(2026, 11, 7, 7, 0, 0, tzinfo=UTC)

    # Future time today (one-shot)
    assert compute_next_run_at(time(7, 30), [], now=now) == datetime(
        2026, 11, 7, 7, 30, 0, tzinfo=UTC
    )

    # Past time today (one-shot -> tomorrow)
    late = datetime(2026, 11, 7, 23, 0, 0, tzinfo=UTC)
    assert compute_next_run_at(time(7, 30), [], now=late) == datetime(
        2026, 11, 8, 7, 30, 0, tzinfo=UTC
    )

    # Next matching weekday (Saturday -> Monday)
    assert compute_next_run_at(time(7, 30), [EnumDays.MONDAY], now=now) == datetime(
        2026, 11, 9, 7, 30, 0, tzinfo=UTC
    )

    # Matching weekday today in future
    assert compute_next_run_at(time(8, 0), [EnumDays.SATURDAY], now=now) == datetime(
        2026, 11, 7, 8, 0, 0, tzinfo=UTC
    )


def test_compute_next_run_after_execution_one_shot_vs_recurring() -> None:
    executed_at = datetime(2026, 11, 7, 8, 0, 0, tzinfo=UTC)

    # One-shot disables itself
    is_enable, next_run = compute_next_run_after_execution(time(8, 0), [], executed_at=executed_at)
    assert is_enable is False
    assert next_run is None

    # Recurring advances to next week's Saturday
    is_enable_rec, next_run_rec = compute_next_run_after_execution(
        time(8, 0), [EnumDays.SATURDAY], executed_at=executed_at
    )
    assert is_enable_rec is True
    assert next_run_rec == datetime(2026, 11, 14, 8, 0, 0, tzinfo=UTC)


# ------------------------------------------------------------------
# Celery + Redis DB-Synced Dispatcher & Recovery
# ------------------------------------------------------------------


async def test_db_synced_dispatcher_survives_redis_restart() -> None:
    repo = FakeDeviceSchedulerRepository()
    publisher = FakeMqttPublisher()
    device_id = generate_uuid7()

    now = datetime(2026, 11, 7, 8, 0, 0, tzinfo=UTC)

    # 1) Due one-shot schedule
    one_shot = await repo.create(
        device_id,
        DeviceRelaySchedulerCreate(
            name="One-shot Pump",
            relay=["R1"],
            status="ON",
            time=time(7, 59),
            duration=15,
            repeat=[],
            is_enable=True,
        ),
        next_run_at=now - timedelta(seconds=30),
    )

    # 2) Due recurring schedule
    recurring = await repo.create(
        device_id,
        DeviceRelaySchedulerCreate(
            name="Saturday Fan",
            relay=["R2"],
            status="ON",
            time=time(8, 0),
            duration=60,
            repeat=[EnumDays.SATURDAY],
            is_enable=True,
        ),
        next_run_at=now,
    )

    # 3) Enabled schedule with missing next_run_at (e.g. inserted directly in DB)
    missing_next = await repo.create(
        device_id,
        DeviceRelaySchedulerCreate(
            name="Unsynced Schedule",
            relay=["R3"],
            status="OFF",
            time=time(9, 0),
            duration=5,
            repeat=[EnumDays.SUNDAY],
            is_enable=True,
        ),
        next_run_at=None,
    )

    dispatched: list[DeviceRelaySchedulerRecord] = []
    count = await dispatch_due_schedules_once(repo, dispatched.append, now=now)
    assert count == 2
    assert {item.id for item in dispatched} == {one_shot.id, recurring.id}

    # Execute dispatched schedules via MQTT publisher
    for item in dispatched:
        await execute_relay_schedule_once(
            publisher,
            device_id=str(item.device_id),
            relays=item.relay,
            status=item.status,
            duration=item.duration,
        )

    assert (f"device/{device_id}/relay/command", "R1=ON\nR1_D=15\n") in publisher.published
    assert (f"device/{device_id}/relay/command", "R2=ON\nR2_D=60\n") in publisher.published

    # Verify DB state after dispatch: one-shot disabled, recurring advanced, missing synced
    reloaded_one_shot = await repo.find_by_id(one_shot.id)
    assert reloaded_one_shot is not None
    assert reloaded_one_shot.is_enable is False
    assert reloaded_one_shot.next_run_at is None
    assert reloaded_one_shot.last_run_at == now

    reloaded_recurring = await repo.find_by_id(recurring.id)
    assert reloaded_recurring is not None
    assert reloaded_recurring.is_enable is True
    assert reloaded_recurring.next_run_at == datetime(2026, 11, 14, 8, 0, 0, tzinfo=UTC)

    reloaded_missing = await repo.find_by_id(missing_next.id)
    assert reloaded_missing is not None
    assert reloaded_missing.next_run_at == datetime(2026, 11, 8, 9, 0, 0, tzinfo=UTC)

    # Re-running poll at same timestamp dispatches nothing (idempotent)
    second_batch: list[DeviceRelaySchedulerRecord] = []
    assert await dispatch_due_schedules_once(repo, second_batch.append, now=now) == 0


def test_celery_app_configuration() -> None:
    settings = Settings(
        redis_url="redis://redis.internal:6379/2",
        scheduler_poll_interval_seconds=20.0,
    )
    celery_instance = create_celery_app(settings)
    assert celery_instance.conf.broker_url == "redis://redis.internal:6379/2"
    assert celery_instance.conf.timezone == "UTC"
    assert "dispatch-due-relay-schedules" in celery_instance.conf.beat_schedule
    assert celery_instance.conf.beat_schedule["dispatch-due-relay-schedules"]["schedule"] == 20.0
