import asyncio
from dataclasses import dataclass
from datetime import datetime
from datetime import time as dt_time
from typing import Any, Protocol
from uuid import UUID

from app.models.auth import AuthenticatedUser
from app.models.enums import EnumDays
from app.models.iot_device import (
    DeviceFeature,
    DeviceFeatureCreate,
    DeviceFeatureUpdate,
    DeviceRelay,
    DeviceRelayCommand,
    DeviceRelayCreate,
    DeviceRelayScheduler,
    DeviceRelaySchedulerCreate,
    DeviceRelaySchedulerUpdate,
    DeviceRelayUpdate,
    DeviceSensor,
    DeviceSensorCreate,
    DeviceSensorUpdate,
    IotDeviceCreate,
    IotDeviceResponse,
    IotDeviceUpdate,
)


@dataclass(slots=True)
class DeviceFeatureRecord:
    """Domain entity for a platform IoT device feature."""

    id: int
    name: str
    description: str
    created_at: datetime


@dataclass(slots=True)
class IotDeviceRecord:
    """Domain entity for an IoT hardware device with feature names."""

    id: UUID
    name: str
    serial: str
    model: str
    feature: list[str]
    user_id: UUID | None
    created_at: datetime


@dataclass(slots=True)
class DeviceSensorRecord:
    """Domain entity for a sensor attached to an IoT device."""

    id: UUID
    name: str
    model: str
    data: Any | None
    updated_at: datetime | None
    device_id: UUID


@dataclass(slots=True)
class DeviceRelayRecord:
    """Domain entity for a relay attached to an IoT device."""

    id: UUID
    relay: str
    name: str
    description: str | None
    status: str
    is_enable: bool
    online_at: datetime | None
    offline_at: datetime | None
    updated_at: datetime | None
    device_id: UUID


@dataclass(slots=True)
class DeviceRelaySchedulerRecord:
    """Domain entity for a DB-synced relay automation schedule."""

    id: UUID
    name: str
    relay: list[str]
    status: str
    time: dt_time
    duration: int
    repeat: list[EnumDays]
    is_enable: bool
    next_run_at: datetime | None
    last_run_at: datetime | None
    updated_at: datetime | None
    created_at: datetime | None
    device_id: UUID


@dataclass(slots=True)
class MqttMessageEvent:
    """Broadcast message received from the MQTT broker."""

    topic: str
    payload: str


class MqttPublisherProtocol(Protocol):
    """Contract for publishing messages to the MQTT broker."""

    async def publish(self, topic: str, payload: str) -> None: ...

    async def publish_json(self, topic: str, payload: Any) -> None: ...


class MqttBroadcasterProtocol(Protocol):
    """Contract for subscribing to internal MQTT message broadcasts."""

    def subscribe(self) -> asyncio.Queue[MqttMessageEvent]: ...

    def unsubscribe(self, queue: asyncio.Queue[MqttMessageEvent]) -> None: ...

    def broadcast(self, message: MqttMessageEvent) -> None: ...


class DeviceFeatureRepositoryProtocol(Protocol):
    """Persistence contract for IoT device features."""

    async def find_all(self) -> list[DeviceFeatureRecord]: ...

    async def find_by_id(self, feature_id: int) -> DeviceFeatureRecord | None: ...

    async def create(self, payload: DeviceFeatureCreate) -> DeviceFeatureRecord: ...

    async def update(
        self, feature_id: int, payload: DeviceFeatureUpdate
    ) -> DeviceFeatureRecord | None: ...

    async def delete(self, feature_id: int) -> DeviceFeatureRecord | None: ...


class IotDeviceRepositoryProtocol(Protocol):
    """Persistence contract for IoT devices and feature mappings."""

    async def find_all(self) -> list[IotDeviceRecord]: ...

    async def find_all_user(self, user_id: UUID) -> list[IotDeviceRecord]: ...

    async def find_by_id(self, device_id: UUID) -> IotDeviceRecord | None: ...

    async def find_user_by_id(self, device_id: UUID, user_id: UUID) -> IotDeviceRecord | None: ...

    async def create(self, payload: IotDeviceCreate) -> IotDeviceRecord: ...

    async def update(self, device_id: UUID, payload: IotDeviceUpdate) -> IotDeviceRecord | None: ...

    async def delete(self, device_id: UUID) -> IotDeviceRecord | None: ...

    async def delete_user(self, device_id: UUID, user_id: UUID) -> IotDeviceRecord | None: ...

    async def sync_features(self, device_id: UUID, feature_ids: list[int]) -> None: ...


class DeviceSensorRepositoryProtocol(Protocol):
    """Persistence contract for IoT device sensors."""

    async def find_by_id(self, sensor_id: UUID) -> DeviceSensorRecord | None: ...

    async def find_by_device(self, device_id: UUID) -> list[DeviceSensorRecord]: ...

    async def create(self, device_id: UUID, payload: DeviceSensorCreate) -> DeviceSensorRecord: ...

    async def update(
        self, sensor_id: UUID, payload: DeviceSensorUpdate
    ) -> DeviceSensorRecord | None: ...

    async def update_telemetry(self, sensor_id: UUID, payload: Any) -> bool: ...

    async def delete(self, sensor_id: UUID) -> DeviceSensorRecord | None: ...


class DeviceRelayRepositoryProtocol(Protocol):
    """Persistence contract for IoT device relays."""

    async def find_by_id(self, relay_id: UUID) -> DeviceRelayRecord | None: ...

    async def find_by_device(self, device_id: UUID) -> list[DeviceRelayRecord]: ...

    async def create(self, device_id: UUID, payload: DeviceRelayCreate) -> DeviceRelayRecord: ...

    async def update(
        self, relay_id: UUID, payload: DeviceRelayUpdate
    ) -> DeviceRelayRecord | None: ...

    async def update_statuses(self, device_id: UUID, statuses: dict[str, str]) -> int: ...

    async def delete(self, relay_id: UUID) -> DeviceRelayRecord | None: ...


class DeviceSchedulerRepositoryProtocol(Protocol):
    """Persistence contract for DB-synced relay schedulers."""

    async def find_by_id(self, scheduler_id: UUID) -> DeviceRelaySchedulerRecord | None: ...

    async def find_by_device(self, device_id: UUID) -> list[DeviceRelaySchedulerRecord]: ...

    async def create(
        self,
        device_id: UUID,
        payload: DeviceRelaySchedulerCreate,
        *,
        next_run_at: datetime | None,
    ) -> DeviceRelaySchedulerRecord: ...

    async def update(
        self,
        scheduler_id: UUID,
        payload: DeviceRelaySchedulerUpdate,
        *,
        next_run_at: datetime | None,
        update_next_run_at: bool = False,
    ) -> DeviceRelaySchedulerRecord | None: ...

    async def delete(self, scheduler_id: UUID) -> DeviceRelaySchedulerRecord | None: ...

    async def claim_due_schedules(
        self, now: datetime, *, limit: int = 100
    ) -> list[DeviceRelaySchedulerRecord]: ...

    async def sync_missing_next_runs(self, now: datetime) -> int: ...


class IotDeviceServiceProtocol(Protocol):
    """Contract for IoT device, feature, sensor, relay, scheduler, and streaming operations."""

    async def get_all_feature(self) -> list[DeviceFeature]: ...

    async def get_one_feature(self, feature_id: int) -> DeviceFeature: ...

    async def add_feature(self, payload: DeviceFeatureCreate) -> DeviceFeature: ...

    async def update_feature(
        self, feature_id: int, payload: DeviceFeatureUpdate
    ) -> DeviceFeature: ...

    async def delete_feature(self, feature_id: int) -> DeviceFeature: ...

    async def get_all_device(self) -> list[IotDeviceResponse]: ...

    async def get_user_all_device(self, user: AuthenticatedUser) -> list[IotDeviceResponse]: ...

    async def get_one_device(
        self, device_id: UUID, user: AuthenticatedUser
    ) -> IotDeviceResponse: ...

    async def add_device(self, payload: IotDeviceCreate) -> IotDeviceResponse: ...

    async def update_device(
        self, device_id: UUID, payload: IotDeviceUpdate, user: AuthenticatedUser
    ) -> IotDeviceResponse: ...

    async def delete_device(self, device_id: UUID) -> IotDeviceResponse: ...

    async def delete_user(self, device_id: UUID, user: AuthenticatedUser) -> IotDeviceResponse: ...

    async def get_all_sensor(self, device_id: UUID) -> list[DeviceSensor]: ...

    async def get_all_sensor_user(
        self, device_id: UUID, user: AuthenticatedUser
    ) -> list[DeviceSensor]: ...

    async def add_sensor(self, device_id: UUID, payload: DeviceSensorCreate) -> DeviceSensor: ...

    async def update_sensor(
        self,
        device_id: UUID,
        sensor_id: UUID,
        user: AuthenticatedUser,
        payload: DeviceSensorUpdate,
    ) -> DeviceSensor: ...

    async def delete_sensor(self, sensor_id: UUID) -> DeviceSensor: ...

    async def get_all_relay(
        self, device_id: UUID, user: AuthenticatedUser
    ) -> list[DeviceRelay]: ...

    async def get_one_relay(
        self, device_id: UUID, relay_id: UUID, user: AuthenticatedUser
    ) -> DeviceRelay: ...

    async def add_relay(self, device_id: UUID, payload: DeviceRelayCreate) -> DeviceRelay: ...

    async def update_relay(
        self,
        device_id: UUID,
        relay_id: UUID,
        user: AuthenticatedUser,
        payload: DeviceRelayUpdate,
    ) -> DeviceRelay: ...

    async def delete_relay(self, relay_id: UUID) -> DeviceRelay: ...

    async def control_relay(
        self, device_id: UUID, user: AuthenticatedUser, payload: DeviceRelayCommand
    ) -> DeviceRelayCommand: ...

    async def get_all_scheduler(
        self, device_id: UUID, user: AuthenticatedUser
    ) -> list[DeviceRelayScheduler]: ...

    async def get_one_scheduler(
        self, device_id: UUID, scheduler_id: UUID, user: AuthenticatedUser
    ) -> DeviceRelayScheduler: ...

    async def add_scheduler(
        self,
        device_id: UUID,
        payload: DeviceRelaySchedulerCreate,
        user: AuthenticatedUser,
    ) -> DeviceRelayScheduler: ...

    async def update_scheduler(
        self,
        device_id: UUID,
        scheduler_id: UUID,
        payload: DeviceRelaySchedulerUpdate,
        user: AuthenticatedUser,
    ) -> DeviceRelayScheduler: ...

    async def delete_scheduler(
        self, device_id: UUID, scheduler_id: UUID, user: AuthenticatedUser
    ) -> DeviceRelayScheduler: ...

    async def stream_sensor(
        self, device_id: UUID, sensor_id: UUID, user: AuthenticatedUser
    ) -> str: ...

    async def stream_device_ws(
        self, device_id: UUID, user: AuthenticatedUser
    ) -> tuple[str, str]: ...
