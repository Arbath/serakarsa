from collections.abc import Sequence
from datetime import UTC, datetime, time, timedelta

from app.models.enums import EnumDays, RelayStatus

_DAY_TO_WEEKDAY: dict[EnumDays, int] = {
    EnumDays.MONDAY: 0,
    EnumDays.TUESDAY: 1,
    EnumDays.WEDNESDAY: 2,
    EnumDays.THURSDAY: 3,
    EnumDays.FRIDAY: 4,
    EnumDays.SATURDAY: 5,
    EnumDays.SUNDAY: 6,
}


def compute_next_run_at(
    schedule_time: time,
    repeat: Sequence[EnumDays],
    *,
    now: datetime | None = None,
) -> datetime:
    """Compute the next UTC execution timestamp for a relay schedule.

    `schedule_time` is interpreted in UTC. When `repeat` is empty, the schedule
    runs once at the next occurrence (today if still in the future, otherwise
    tomorrow). When `repeat` is non-empty, the earliest matching weekday strictly
    after `now` within the next 7 days is returned.
    """
    current = (now or datetime.now(UTC)).astimezone(UTC)
    naive_time = schedule_time.replace(tzinfo=None)
    today = current.date()

    if not repeat:
        for offset in (0, 1):
            candidate = datetime.combine(today + timedelta(days=offset), naive_time, tzinfo=UTC)
            if candidate > current:
                return candidate
        return datetime.combine(today + timedelta(days=1), naive_time, tzinfo=UTC)

    target_weekdays = {_DAY_TO_WEEKDAY[day] for day in repeat}
    for offset in range(0, 8):
        target_date = today + timedelta(days=offset)
        if target_date.weekday() not in target_weekdays:
            continue
        candidate = datetime.combine(target_date, naive_time, tzinfo=UTC)
        if candidate > current:
            return candidate

    return datetime.combine(today + timedelta(days=7), naive_time, tzinfo=UTC)


def compute_next_run_after_execution(
    schedule_time: time,
    repeat: Sequence[EnumDays],
    *,
    executed_at: datetime,
) -> tuple[bool, datetime | None]:
    """Return `(is_enable, next_run_at)` after a scheduled job has been triggered.

    One-shot schedules (`repeat == []`) are automatically disabled after running.
    Recurring schedules advance to their next matching UTC occurrence.
    """
    if not repeat:
        return False, None
    next_run = compute_next_run_at(schedule_time, repeat, now=executed_at)
    return True, next_run


def format_relay_mqtt_payload(
    relays: Sequence[str],
    status: str | RelayStatus,
    duration: int | None = None,
) -> str:
    """Format relay control parameters into the ESP32/Mosquitto plain-text payload.

    Without duration: `"R1=ON\\nR2=ON\\n"`.
    With duration 10s: `"R1=ON\\nR1_D=10\\nR2=ON\\nR2_D=10\\n"`.
    """
    status_str = status.value if isinstance(status, RelayStatus) else status.strip().upper()
    lines: list[str] = []
    for relay_code in relays:
        lines.append(f"{relay_code}={status_str}\n")
        if duration is not None:
            lines.append(f"{relay_code}_D={duration}\n")
    return "".join(lines)
