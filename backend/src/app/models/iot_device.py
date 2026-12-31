from datetime import datetime
from datetime import time as dt_time
from typing import Any
from uuid import UUID

from pydantic import BaseModel, Field

from app.models.enums import EnumDays, RelayStatus
from app.utils.scheduler import format_relay_mqtt_payload


class DeviceFeature(BaseModel):
    """Platform-wide IoT device feature."""

    id: int
    name: str
    description: str
    created_at: datetime


class DeviceFeatureCreate(BaseModel):
    """Request payload for creating an IoT device feature."""

    name: str = Field(min_length=1, max_length=255, examples=["irrigation"])
    description: str = Field(min_length=1, max_length=255, examples=["Automatic watering relay"])


class DeviceFeatureUpdate(BaseModel):
    """Request payload for partially updating an IoT device feature."""

    name: str | None = Field(default=None, min_length=1, max_length=255)
    description: str | None = Field(default=None, min_length=1, max_length=255)


class IotDeviceResponse(BaseModel):
    """IoT hardware device representation with attached feature names."""

    id: UUID
    name: str
    serial: str
    model: str
    feature: list[str]
    user_id: UUID | None = None
    created_at: datetime


class IotDeviceCreate(BaseModel):
    """Request payload for creating a new IoT device (admin only)."""

    name: str = Field(min_length=1, max_length=255, examples=["Greenhouse Node A"])
    serial: str = Field(min_length=1, max_length=255, examples=["SN-GH-001"])
    model: str = Field(min_length=1, max_length=255, examples=["ESP32-S3"])
    user_id: UUID | None = None
    feature: list[int] | None = None


class IotDeviceUpdate(BaseModel):
    """Request payload for updating an IoT device."""

    name: str | None = Field(default=None, min_length=1, max_length=255)
    serial: str | None = Field(default=None, min_length=1, max_length=255)
    model: str | None = Field(default=None, min_length=1, max_length=255)
    user_id: UUID | None = None
    feature: list[int] | None = None


class DeviceSensor(BaseModel):
    """Sensor module attached to an IoT device."""

    id: UUID
    name: str
    model: str
    data: Any | None = None
    updated_at: datetime | None = None
    device_id: UUID


class DeviceSensorCreate(BaseModel):
    """Request payload for adding a sensor to an IoT device (admin only)."""

    name: str = Field(min_length=1, max_length=50, examples=["DHT22 Air"])
    model: str = Field(min_length=1, max_length=50, examples=["DHT22"])
    data: Any | None = None


class DeviceSensorUpdate(BaseModel):
    """Request payload for updating a sensor on an IoT device."""

    name: str | None = Field(default=None, min_length=1, max_length=50)
    model: str | None = Field(default=None, min_length=1, max_length=50)
    data: Any | None = None


class DeviceRelay(BaseModel):
    """Relay actuator attached to an IoT device."""

    id: UUID
    relay: str
    name: str
    description: str | None = None
    status: str
    is_enable: bool
    online_at: datetime | None = None
    offline_at: datetime | None = None
    updated_at: datetime | None = None
    device_id: UUID


class DeviceRelayCreate(BaseModel):
    """Request payload for adding a relay to an IoT device (admin only)."""

    relay: str = Field(min_length=1, max_length=3, examples=["R1"])
    name: str = Field(min_length=1, max_length=50, examples=["Water Pump"])
    description: str | None = Field(default=None, max_length=255)
    status: str = Field(min_length=1, max_length=10, examples=["OFF"])
    is_enable: bool | None = None


class DeviceRelayUpdate(BaseModel):
    """Request payload for updating a relay on an IoT device."""

    relay: str | None = Field(default=None, min_length=1, max_length=3)
    name: str | None = Field(default=None, min_length=1, max_length=50)
    description: str | None = Field(default=None, max_length=255)
    status: str | None = Field(default=None, min_length=1, max_length=10)
    is_enable: bool | None = None


class DeviceRelayCommand(BaseModel):
    """Command payload for switching one or more relays via MQTT."""

    relay: list[str] = Field(min_length=1, examples=[["R1", "R2"]])
    status: RelayStatus
    duration: int | None = Field(default=None, ge=1)
    scheduler_id: UUID | None = None

    def to_mqtt_payload(self) -> str:
        """Serialize relay command into the MQTT line-based protocol."""
        return format_relay_mqtt_payload(self.relay, self.status, self.duration)


class DeviceRelayScheduler(BaseModel):
    """Time-based relay automation schedule persisted in PostgreSQL."""

    id: UUID
    name: str | None = None
    relay: list[str]
    status: str
    time: dt_time
    duration: int
    repeat: list[EnumDays]
    is_enable: bool
    next_run_at: datetime | None = None
    last_run_at: datetime | None = None
    updated_at: datetime | None = None
    created_at: datetime | None = None
    device_id: UUID


class DeviceRelaySchedulerCreate(BaseModel):
    """Request payload for creating a relay schedule (time in UTC)."""

    name: str = Field(min_length=1, max_length=255, examples=["Morning Watering"])
    relay: list[str] = Field(min_length=1, examples=[["R1"]])
    status: str = Field(default="ON", min_length=1, max_length=20, examples=["ON"])
    time: dt_time = Field(examples=["06:30:00"])
    duration: int | None = Field(default=None, ge=1, examples=[60])
    repeat: list[EnumDays] | None = None
    is_enable: bool | None = None


class DeviceRelaySchedulerUpdate(BaseModel):
    """Request payload for partially updating a relay schedule."""

    name: str | None = Field(default=None, min_length=1, max_length=255)
    relay: list[str] | None = Field(default=None, min_length=1)
    status: str | None = Field(default=None, min_length=1, max_length=20)
    time: dt_time | None = None
    duration: int | None = Field(default=None, ge=1)
    repeat: list[EnumDays] | None = None
    is_enable: bool | None = None
