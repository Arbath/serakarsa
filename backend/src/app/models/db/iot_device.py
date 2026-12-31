from datetime import datetime
from datetime import time as dt_time
from typing import Any
from uuid import UUID

from sqlalchemy import Boolean, DateTime, ForeignKey, Index, Integer, String, Time, func, text
from sqlalchemy.dialects.postgresql import JSONB
from sqlalchemy.dialects.postgresql import UUID as PGUUID
from sqlalchemy.orm import Mapped, mapped_column, relationship

from app.database import Base
from app.utils.uuid import generate_uuid7


class DeviceFeatureModel(Base):
    """Database model for platform-wide IoT device features (`device_feature` table)."""

    __tablename__ = "device_feature"

    id: Mapped[int] = mapped_column(Integer, primary_key=True, autoincrement=True)
    name: Mapped[str] = mapped_column(String(255), unique=True, nullable=False)
    description: Mapped[str] = mapped_column(String(255), nullable=False)
    created_at: Mapped[datetime] = mapped_column(
        DateTime(timezone=True),
        server_default=func.now(),
        nullable=False,
    )


class IotDeviceModel(Base):
    """Database model for IoT hardware devices (`device` table)."""

    __tablename__ = "device"

    id: Mapped[UUID] = mapped_column(
        PGUUID(as_uuid=True),
        primary_key=True,
        default=generate_uuid7,
    )
    name: Mapped[str] = mapped_column(String(255), nullable=False)
    serial: Mapped[str] = mapped_column(String(255), unique=True, nullable=False)
    model: Mapped[str] = mapped_column(String(255), nullable=False)
    created_at: Mapped[datetime] = mapped_column(
        DateTime(timezone=True),
        server_default=func.now(),
        nullable=False,
    )
    user_id: Mapped[UUID | None] = mapped_column(
        PGUUID(as_uuid=True),
        ForeignKey("users.id", ondelete="SET NULL"),
        index=True,
        nullable=True,
    )

    sensors = relationship(
        "DeviceSensorModel",
        back_populates="device",
        cascade="all, delete-orphan",
    )
    relays = relationship(
        "DeviceRelayModel",
        back_populates="device",
        cascade="all, delete-orphan",
    )
    schedulers = relationship(
        "DeviceRelaySchedulerModel",
        back_populates="device",
        cascade="all, delete-orphan",
    )


class DeviceFeatureMappingModel(Base):
    """Association table mapping IoT devices to device features (`device_feature_mapping`)."""

    __tablename__ = "device_feature_mapping"

    device_id: Mapped[UUID] = mapped_column(
        PGUUID(as_uuid=True),
        ForeignKey("device.id", ondelete="CASCADE"),
        primary_key=True,
        nullable=False,
    )
    feature_id: Mapped[int] = mapped_column(
        Integer,
        ForeignKey("device_feature.id", ondelete="CASCADE"),
        primary_key=True,
        nullable=False,
    )
    created_at: Mapped[datetime] = mapped_column(
        DateTime(timezone=True),
        server_default=func.now(),
        nullable=False,
    )


class DeviceSensorModel(Base):
    """Database model for sensors attached to an IoT device (`device_sensor` table)."""

    __tablename__ = "device_sensor"

    id: Mapped[UUID] = mapped_column(
        PGUUID(as_uuid=True),
        primary_key=True,
        default=generate_uuid7,
    )
    name: Mapped[str] = mapped_column(String(50), nullable=False)
    model: Mapped[str] = mapped_column(String(50), nullable=False)
    data: Mapped[Any | None] = mapped_column(JSONB, nullable=True)
    is_enable: Mapped[bool] = mapped_column(
        Boolean,
        default=True,
        server_default=text("true"),
        nullable=False,
    )
    updated_at: Mapped[datetime | None] = mapped_column(DateTime(timezone=True), nullable=True)
    device_id: Mapped[UUID] = mapped_column(
        PGUUID(as_uuid=True),
        ForeignKey("device.id", ondelete="CASCADE"),
        index=True,
        nullable=False,
    )

    device = relationship("IotDeviceModel", back_populates="sensors")


class DeviceRelayModel(Base):
    """Database model for relays attached to an IoT device (`device_relay` table)."""

    __tablename__ = "device_relay"

    id: Mapped[UUID] = mapped_column(
        PGUUID(as_uuid=True),
        primary_key=True,
        default=generate_uuid7,
    )
    relay: Mapped[str] = mapped_column(String(3), nullable=False)
    name: Mapped[str] = mapped_column(String(50), nullable=False)
    description: Mapped[str | None] = mapped_column(String(255), nullable=True)
    status: Mapped[str] = mapped_column(String(10), nullable=False)
    is_enable: Mapped[bool] = mapped_column(
        Boolean,
        default=True,
        server_default=text("true"),
        nullable=False,
    )
    online_at: Mapped[datetime | None] = mapped_column(DateTime(timezone=True), nullable=True)
    offline_at: Mapped[datetime | None] = mapped_column(DateTime(timezone=True), nullable=True)
    updated_at: Mapped[datetime | None] = mapped_column(DateTime(timezone=True), nullable=True)
    device_id: Mapped[UUID] = mapped_column(
        PGUUID(as_uuid=True),
        ForeignKey("device.id", ondelete="CASCADE"),
        index=True,
        nullable=False,
    )

    device = relationship("IotDeviceModel", back_populates="relays")


class DeviceRelaySchedulerModel(Base):
    """Database model for DB-synced relay schedules (`device_relay_scheduler` table)."""

    __tablename__ = "device_relay_scheduler"
    __table_args__ = (Index("ix_device_relay_scheduler_due", "is_enable", "next_run_at"),)

    id: Mapped[UUID] = mapped_column(
        PGUUID(as_uuid=True),
        primary_key=True,
        default=generate_uuid7,
    )
    name: Mapped[str] = mapped_column(String(255), nullable=False)
    relay: Mapped[list[str]] = mapped_column(JSONB, nullable=False)
    status: Mapped[str] = mapped_column(
        String(20),
        default="ON",
        server_default="ON",
        nullable=False,
    )
    time: Mapped[dt_time] = mapped_column(Time, nullable=False)
    duration: Mapped[int] = mapped_column(
        Integer,
        default=1,
        server_default=text("1"),
        nullable=False,
    )
    repeat: Mapped[list[str]] = mapped_column(
        JSONB,
        default=list,
        server_default=text("'[]'::jsonb"),
        nullable=False,
    )
    is_enable: Mapped[bool] = mapped_column(
        Boolean,
        default=True,
        server_default=text("true"),
        nullable=False,
    )
    next_run_at: Mapped[datetime | None] = mapped_column(DateTime(timezone=True), nullable=True)
    last_run_at: Mapped[datetime | None] = mapped_column(DateTime(timezone=True), nullable=True)
    updated_at: Mapped[datetime | None] = mapped_column(DateTime(timezone=True), nullable=True)
    created_at: Mapped[datetime] = mapped_column(
        DateTime(timezone=True),
        server_default=func.now(),
        nullable=False,
    )
    device_id: Mapped[UUID] = mapped_column(
        PGUUID(as_uuid=True),
        ForeignKey("device.id", ondelete="CASCADE"),
        index=True,
        nullable=False,
    )

    device = relationship("IotDeviceModel", back_populates="schedulers")
