import json
from dataclasses import replace
from datetime import UTC, datetime
from typing import Any
from uuid import UUID

from app.domain.exceptions import BadRequestError
from app.domain.iot_device import (
    DeviceFeatureRecord,
    DeviceRelayRecord,
    DeviceRelaySchedulerRecord,
    DeviceSensorRecord,
    IotDeviceRecord,
)
from app.models.iot_device import (
    DeviceFeatureCreate,
    DeviceFeatureUpdate,
    DeviceRelayCreate,
    DeviceRelaySchedulerCreate,
    DeviceRelaySchedulerUpdate,
    DeviceRelayUpdate,
    DeviceSensorCreate,
    DeviceSensorUpdate,
    IotDeviceCreate,
    IotDeviceUpdate,
)
from app.utils.scheduler import compute_next_run_after_execution, compute_next_run_at
from app.utils.uuid import generate_uuid7


class FakeMqttPublisher:
    """In-memory fake MQTT publisher recording all published messages."""

    def __init__(self) -> None:
        self.published: list[tuple[str, str]] = []
        self.should_fail: bool = False

    async def publish(self, topic: str, payload: str) -> None:
        if self.should_fail:
            raise RuntimeError("Simulated MQTT broker failure")
        self.published.append((topic, payload))

    async def publish_json(self, topic: str, payload: Any) -> None:
        await self.publish(topic, json.dumps(payload))


class FakeDeviceFeatureRepository:
    """In-memory fake implementing DeviceFeatureRepositoryProtocol."""

    def __init__(self) -> None:
        self._items: dict[int, DeviceFeatureRecord] = {}
        self._next_id = 1

    async def find_all(self) -> list[DeviceFeatureRecord]:
        return sorted(self._items.values(), key=lambda f: f.id)

    async def find_by_id(self, feature_id: int) -> DeviceFeatureRecord | None:
        return self._items.get(feature_id)

    async def create(self, payload: DeviceFeatureCreate) -> DeviceFeatureRecord:
        if any(item.name == payload.name for item in self._items.values()):
            raise BadRequestError("Feature name already exists")
        record = DeviceFeatureRecord(
            id=self._next_id,
            name=payload.name,
            description=payload.description,
            created_at=datetime.now(UTC),
        )
        self._items[record.id] = record
        self._next_id += 1
        return record

    async def update(
        self, feature_id: int, payload: DeviceFeatureUpdate
    ) -> DeviceFeatureRecord | None:
        existing = self._items.get(feature_id)
        if existing is None:
            return None
        if payload.name is not None and any(
            item.name == payload.name and item.id != feature_id for item in self._items.values()
        ):
            raise BadRequestError("Feature name already exists")
        updated = replace(
            existing,
            name=payload.name if payload.name is not None else existing.name,
            description=(
                payload.description if payload.description is not None else existing.description
            ),
        )
        self._items[feature_id] = updated
        return updated

    async def delete(self, feature_id: int) -> DeviceFeatureRecord | None:
        return self._items.pop(feature_id, None)


class FakeIotDeviceRepository:
    """In-memory fake implementing IotDeviceRepositoryProtocol."""

    def __init__(self, feature_repo: FakeDeviceFeatureRepository) -> None:
        self._feature_repo = feature_repo
        self._items: dict[UUID, IotDeviceRecord] = {}
        self._feature_mappings: dict[UUID, list[int]] = {}

    def _with_features(self, record: IotDeviceRecord) -> IotDeviceRecord:
        fids = self._feature_mappings.get(record.id, [])
        names: list[str] = []
        for fid in fids:
            feature = self._feature_repo._items.get(fid)
            if feature is not None:
                names.append(feature.name)
        return replace(record, feature=names)

    async def find_all(self) -> list[IotDeviceRecord]:
        return [
            self._with_features(item)
            for item in sorted(self._items.values(), key=lambda d: d.created_at, reverse=True)
        ]

    async def find_all_user(self, user_id: UUID) -> list[IotDeviceRecord]:
        return [
            self._with_features(item)
            for item in sorted(self._items.values(), key=lambda d: d.created_at, reverse=True)
            if item.user_id == user_id
        ]

    async def find_by_id(self, device_id: UUID) -> IotDeviceRecord | None:
        item = self._items.get(device_id)
        return self._with_features(item) if item is not None else None

    async def find_user_by_id(self, device_id: UUID, user_id: UUID) -> IotDeviceRecord | None:
        item = self._items.get(device_id)
        if item is None or item.user_id != user_id:
            return None
        return self._with_features(item)

    async def create(self, payload: IotDeviceCreate) -> IotDeviceRecord:
        if any(item.serial == payload.serial for item in self._items.values()):
            raise BadRequestError("Device serial already exists or user_id is invalid")
        record = IotDeviceRecord(
            id=generate_uuid7(),
            name=payload.name,
            serial=payload.serial,
            model=payload.model,
            feature=[],
            user_id=payload.user_id,
            created_at=datetime.now(UTC),
        )
        self._items[record.id] = record
        self._feature_mappings[record.id] = []
        return record

    async def update(self, device_id: UUID, payload: IotDeviceUpdate) -> IotDeviceRecord | None:
        existing = self._items.get(device_id)
        if existing is None:
            return None
        if payload.serial is not None and any(
            item.serial == payload.serial and item.id != device_id for item in self._items.values()
        ):
            raise BadRequestError("Device serial already exists or user_id is invalid")
        updated = replace(
            existing,
            name=payload.name if payload.name is not None else existing.name,
            serial=payload.serial if payload.serial is not None else existing.serial,
            model=payload.model if payload.model is not None else existing.model,
            user_id=payload.user_id if payload.user_id is not None else existing.user_id,
        )
        self._items[device_id] = updated
        return self._with_features(updated)

    async def delete(self, device_id: UUID) -> IotDeviceRecord | None:
        item = self._items.pop(device_id, None)
        if item is None:
            return None
        res = self._with_features(item)
        self._feature_mappings.pop(device_id, None)
        return res

    async def delete_user(self, device_id: UUID, user_id: UUID) -> IotDeviceRecord | None:
        existing = self._items.get(device_id)
        if existing is None or existing.user_id != user_id:
            return None
        updated = replace(existing, user_id=None)
        self._items[device_id] = updated
        return self._with_features(updated)

    async def sync_features(self, device_id: UUID, feature_ids: list[int]) -> None:
        for fid in feature_ids:
            if fid not in self._feature_repo._items:
                raise BadRequestError("One or more feature IDs do not exist")
        self._feature_mappings[device_id] = list(dict.fromkeys(feature_ids))


class FakeDeviceSensorRepository:
    """In-memory fake implementing DeviceSensorRepositoryProtocol."""

    def __init__(self) -> None:
        self._items: dict[UUID, DeviceSensorRecord] = {}

    async def find_by_id(self, sensor_id: UUID) -> DeviceSensorRecord | None:
        return self._items.get(sensor_id)

    async def find_by_device(self, device_id: UUID) -> list[DeviceSensorRecord]:
        return sorted(
            [item for item in self._items.values() if item.device_id == device_id],
            key=lambda s: s.name,
        )

    async def create(self, device_id: UUID, payload: DeviceSensorCreate) -> DeviceSensorRecord:
        record = DeviceSensorRecord(
            id=generate_uuid7(),
            name=payload.name,
            model=payload.model,
            data=payload.data,
            updated_at=datetime.now(UTC),
            device_id=device_id,
        )
        self._items[record.id] = record
        return record

    async def update(
        self, sensor_id: UUID, payload: DeviceSensorUpdate
    ) -> DeviceSensorRecord | None:
        existing = self._items.get(sensor_id)
        if existing is None:
            return None
        updated = replace(
            existing,
            name=payload.name if payload.name is not None else existing.name,
            model=payload.model if payload.model is not None else existing.model,
            data=payload.data if payload.data is not None else existing.data,
            updated_at=datetime.now(UTC),
        )
        self._items[sensor_id] = updated
        return updated

    async def update_telemetry(self, sensor_id: UUID, payload: Any) -> bool:
        existing = self._items.get(sensor_id)
        if existing is None:
            return False
        self._items[sensor_id] = replace(existing, data=payload, updated_at=datetime.now(UTC))
        return True

    async def delete(self, sensor_id: UUID) -> DeviceSensorRecord | None:
        return self._items.pop(sensor_id, None)


class FakeDeviceRelayRepository:
    """In-memory fake implementing DeviceRelayRepositoryProtocol."""

    def __init__(self) -> None:
        self._items: dict[UUID, DeviceRelayRecord] = {}

    async def find_by_id(self, relay_id: UUID) -> DeviceRelayRecord | None:
        return self._items.get(relay_id)

    async def find_by_device(self, device_id: UUID) -> list[DeviceRelayRecord]:
        return sorted(
            [item for item in self._items.values() if item.device_id == device_id],
            key=lambda r: r.name,
        )

    async def create(self, device_id: UUID, payload: DeviceRelayCreate) -> DeviceRelayRecord:
        record = DeviceRelayRecord(
            id=generate_uuid7(),
            relay=payload.relay,
            name=payload.name,
            description=payload.description,
            status=payload.status,
            is_enable=True if payload.is_enable is None else payload.is_enable,
            online_at=None,
            offline_at=None,
            updated_at=None,
            device_id=device_id,
        )
        self._items[record.id] = record
        return record

    async def update(self, relay_id: UUID, payload: DeviceRelayUpdate) -> DeviceRelayRecord | None:
        existing = self._items.get(relay_id)
        if existing is None:
            return None
        updated = replace(
            existing,
            relay=payload.relay if payload.relay is not None else existing.relay,
            name=payload.name if payload.name is not None else existing.name,
            description=(
                payload.description if payload.description is not None else existing.description
            ),
            status=payload.status if payload.status is not None else existing.status,
            is_enable=payload.is_enable if payload.is_enable is not None else existing.is_enable,
            updated_at=datetime.now(UTC),
        )
        self._items[relay_id] = updated
        return updated

    async def update_statuses(self, device_id: UUID, statuses: dict[str, str]) -> int:
        now = datetime.now(UTC)
        count = 0
        for rid, item in list(self._items.items()):
            if item.device_id == device_id and item.relay in statuses:
                new_status = statuses[item.relay]
                self._items[rid] = replace(
                    item,
                    status=new_status,
                    updated_at=now,
                    online_at=now if new_status == "ON" else item.online_at,
                    offline_at=now if new_status == "OFF" else item.offline_at,
                )
                count += 1
        return count

    async def delete(self, relay_id: UUID) -> DeviceRelayRecord | None:
        return self._items.pop(relay_id, None)


class FakeDeviceSchedulerRepository:
    """In-memory fake implementing DeviceSchedulerRepositoryProtocol."""

    def __init__(self) -> None:
        self._items: dict[UUID, DeviceRelaySchedulerRecord] = {}

    async def find_by_id(self, scheduler_id: UUID) -> DeviceRelaySchedulerRecord | None:
        return self._items.get(scheduler_id)

    async def find_by_device(self, device_id: UUID) -> list[DeviceRelaySchedulerRecord]:
        return sorted(
            [item for item in self._items.values() if item.device_id == device_id],
            key=lambda s: s.time,
        )

    async def create(
        self,
        device_id: UUID,
        payload: DeviceRelaySchedulerCreate,
        *,
        next_run_at: datetime | None,
    ) -> DeviceRelaySchedulerRecord:
        now = datetime.now(UTC)
        record = DeviceRelaySchedulerRecord(
            id=generate_uuid7(),
            name=payload.name,
            relay=list(payload.relay),
            status=payload.status,
            time=payload.time,
            duration=1 if payload.duration is None else payload.duration,
            repeat=list(payload.repeat) if payload.repeat else [],
            is_enable=True if payload.is_enable is None else payload.is_enable,
            next_run_at=next_run_at,
            last_run_at=None,
            updated_at=None,
            created_at=now,
            device_id=device_id,
        )
        self._items[record.id] = record
        return record

    async def update(
        self,
        scheduler_id: UUID,
        payload: DeviceRelaySchedulerUpdate,
        *,
        next_run_at: datetime | None,
        update_next_run_at: bool = False,
    ) -> DeviceRelaySchedulerRecord | None:
        existing = self._items.get(scheduler_id)
        if existing is None:
            return None
        updated = replace(
            existing,
            name=payload.name if payload.name is not None else existing.name,
            relay=list(payload.relay) if payload.relay is not None else existing.relay,
            status=payload.status if payload.status is not None else existing.status,
            time=payload.time if payload.time is not None else existing.time,
            duration=payload.duration if payload.duration is not None else existing.duration,
            repeat=list(payload.repeat) if payload.repeat is not None else existing.repeat,
            is_enable=payload.is_enable if payload.is_enable is not None else existing.is_enable,
            next_run_at=next_run_at if update_next_run_at else existing.next_run_at,
            updated_at=datetime.now(UTC),
        )
        self._items[scheduler_id] = updated
        return updated

    async def delete(self, scheduler_id: UUID) -> DeviceRelaySchedulerRecord | None:
        return self._items.pop(scheduler_id, None)

    async def claim_due_schedules(
        self, now: datetime, *, limit: int = 100
    ) -> list[DeviceRelaySchedulerRecord]:
        due = [
            item
            for item in self._items.values()
            if item.is_enable and item.next_run_at is not None and item.next_run_at <= now
        ]
        due.sort(key=lambda item: item.next_run_at or now)
        claimed: list[DeviceRelaySchedulerRecord] = []
        for item in due[:limit]:
            is_enable, next_run = compute_next_run_after_execution(
                item.time,
                item.repeat,
                executed_at=now,
            )
            updated = replace(
                item,
                last_run_at=now,
                updated_at=now,
                is_enable=is_enable,
                next_run_at=next_run,
            )
            self._items[item.id] = updated
            claimed.append(updated)
        return claimed

    async def sync_missing_next_runs(self, now: datetime) -> int:
        synced = 0
        for sid, item in list(self._items.items()):
            if item.is_enable and item.next_run_at is None:
                self._items[sid] = replace(
                    item,
                    next_run_at=compute_next_run_at(item.time, item.repeat, now=now),
                    updated_at=now,
                )
                synced += 1
        return synced
