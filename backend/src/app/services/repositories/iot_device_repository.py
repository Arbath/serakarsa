from collections import defaultdict
from datetime import UTC, datetime
from typing import Any
from uuid import UUID

from sqlalchemy import case, delete, func, select, update
from sqlalchemy.exc import IntegrityError
from sqlalchemy.ext.asyncio import AsyncSession

from app.domain.exceptions import BadRequestError
from app.domain.iot_device import (
    DeviceFeatureRecord,
    DeviceRelayRecord,
    DeviceRelaySchedulerRecord,
    DeviceSensorRecord,
    IotDeviceRecord,
)
from app.models.db.iot_device import (
    DeviceFeatureMappingModel,
    DeviceFeatureModel,
    DeviceRelayModel,
    DeviceRelaySchedulerModel,
    DeviceSensorModel,
    IotDeviceModel,
)
from app.models.enums import EnumDays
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


def _to_feature_record(model: DeviceFeatureModel) -> DeviceFeatureRecord:
    return DeviceFeatureRecord(
        id=model.id,
        name=model.name,
        description=model.description,
        created_at=model.created_at,
    )


def _to_device_record(model: IotDeviceModel, features: list[str]) -> IotDeviceRecord:
    return IotDeviceRecord(
        id=model.id,
        name=model.name,
        serial=model.serial,
        model=model.model,
        feature=features,
        user_id=model.user_id,
        created_at=model.created_at,
    )


def _to_sensor_record(model: DeviceSensorModel) -> DeviceSensorRecord:
    return DeviceSensorRecord(
        id=model.id,
        name=model.name,
        model=model.model,
        data=model.data,
        updated_at=model.updated_at,
        device_id=model.device_id,
    )


def _to_relay_record(model: DeviceRelayModel) -> DeviceRelayRecord:
    return DeviceRelayRecord(
        id=model.id,
        relay=model.relay,
        name=model.name,
        description=model.description,
        status=model.status,
        is_enable=model.is_enable,
        online_at=model.online_at,
        offline_at=model.offline_at,
        updated_at=model.updated_at,
        device_id=model.device_id,
    )


def _parse_repeat_days(raw: list[str] | None) -> list[EnumDays]:
    if not raw:
        return []
    parsed: list[EnumDays] = []
    for item in raw:
        try:
            parsed.append(EnumDays(item))
        except ValueError:
            continue
    return parsed


def _to_scheduler_record(model: DeviceRelaySchedulerModel) -> DeviceRelaySchedulerRecord:
    return DeviceRelaySchedulerRecord(
        id=model.id,
        name=model.name,
        relay=list(model.relay),
        status=model.status,
        time=model.time,
        duration=model.duration,
        repeat=_parse_repeat_days(model.repeat),
        is_enable=model.is_enable,
        next_run_at=model.next_run_at,
        last_run_at=model.last_run_at,
        updated_at=model.updated_at,
        created_at=model.created_at,
        device_id=model.device_id,
    )


class SQLAlchemyDeviceFeatureRepository:
    """Async SQLAlchemy implementation of DeviceFeatureRepositoryProtocol."""

    def __init__(self, session: AsyncSession) -> None:
        self._session = session

    async def find_all(self) -> list[DeviceFeatureRecord]:
        stmt = select(DeviceFeatureModel).order_by(DeviceFeatureModel.id.asc())
        result = await self._session.execute(stmt)
        return [_to_feature_record(model) for model in result.scalars().all()]

    async def find_by_id(self, feature_id: int) -> DeviceFeatureRecord | None:
        model = await self._session.get(DeviceFeatureModel, feature_id)
        return _to_feature_record(model) if model is not None else None

    async def create(self, payload: DeviceFeatureCreate) -> DeviceFeatureRecord:
        model = DeviceFeatureModel(name=payload.name, description=payload.description)
        self._session.add(model)
        try:
            await self._session.commit()
        except IntegrityError as exc:
            await self._session.rollback()
            raise BadRequestError("Feature name already exists") from exc
        await self._session.refresh(model)
        return _to_feature_record(model)

    async def update(
        self, feature_id: int, payload: DeviceFeatureUpdate
    ) -> DeviceFeatureRecord | None:
        model = await self._session.get(DeviceFeatureModel, feature_id)
        if model is None:
            return None
        if payload.name is not None:
            model.name = payload.name
        if payload.description is not None:
            model.description = payload.description
        try:
            await self._session.commit()
        except IntegrityError as exc:
            await self._session.rollback()
            raise BadRequestError("Feature name already exists") from exc
        await self._session.refresh(model)
        return _to_feature_record(model)

    async def delete(self, feature_id: int) -> DeviceFeatureRecord | None:
        model = await self._session.get(DeviceFeatureModel, feature_id)
        if model is None:
            return None
        record = _to_feature_record(model)
        await self._session.delete(model)
        await self._session.commit()
        return record


class SQLAlchemyIotDeviceRepository:
    """Async SQLAlchemy implementation of IotDeviceRepositoryProtocol."""

    def __init__(self, session: AsyncSession) -> None:
        self._session = session

    async def _load_features_map(self, device_ids: list[UUID]) -> dict[UUID, list[str]]:
        if not device_ids:
            return {}
        stmt = (
            select(DeviceFeatureMappingModel.device_id, DeviceFeatureModel.name)
            .join(
                DeviceFeatureModel,
                DeviceFeatureMappingModel.feature_id == DeviceFeatureModel.id,
            )
            .where(DeviceFeatureMappingModel.device_id.in_(device_ids))
            .order_by(DeviceFeatureModel.id.asc())
        )
        result = await self._session.execute(stmt)
        features_map: dict[UUID, list[str]] = defaultdict(list)
        for device_id, feature_name in result.all():
            features_map[device_id].append(feature_name)
        return features_map

    async def find_all(self) -> list[IotDeviceRecord]:
        stmt = select(IotDeviceModel).order_by(IotDeviceModel.created_at.desc())
        result = await self._session.execute(stmt)
        models = list(result.scalars().all())
        features_map = await self._load_features_map([m.id for m in models])
        return [_to_device_record(m, features_map.get(m.id, [])) for m in models]

    async def find_all_user(self, user_id: UUID) -> list[IotDeviceRecord]:
        stmt = (
            select(IotDeviceModel)
            .where(IotDeviceModel.user_id == user_id)
            .order_by(IotDeviceModel.created_at.desc())
        )
        result = await self._session.execute(stmt)
        models = list(result.scalars().all())
        features_map = await self._load_features_map([m.id for m in models])
        return [_to_device_record(m, features_map.get(m.id, [])) for m in models]

    async def find_by_id(self, device_id: UUID) -> IotDeviceRecord | None:
        model = await self._session.get(IotDeviceModel, device_id)
        if model is None:
            return None
        features_map = await self._load_features_map([model.id])
        return _to_device_record(model, features_map.get(model.id, []))

    async def find_user_by_id(self, device_id: UUID, user_id: UUID) -> IotDeviceRecord | None:
        stmt = select(IotDeviceModel).where(
            IotDeviceModel.id == device_id,
            IotDeviceModel.user_id == user_id,
        )
        result = await self._session.execute(stmt)
        model = result.scalar_one_or_none()
        if model is None:
            return None
        features_map = await self._load_features_map([model.id])
        return _to_device_record(model, features_map.get(model.id, []))

    async def create(self, payload: IotDeviceCreate) -> IotDeviceRecord:
        model = IotDeviceModel(
            id=generate_uuid7(),
            name=payload.name,
            serial=payload.serial,
            model=payload.model,
            user_id=payload.user_id,
        )
        self._session.add(model)
        try:
            await self._session.commit()
        except IntegrityError as exc:
            await self._session.rollback()
            raise BadRequestError("Device serial already exists or user_id is invalid") from exc
        await self._session.refresh(model)
        return _to_device_record(model, [])

    async def update(self, device_id: UUID, payload: IotDeviceUpdate) -> IotDeviceRecord | None:
        model = await self._session.get(IotDeviceModel, device_id)
        if model is None:
            return None
        if payload.name is not None:
            model.name = payload.name
        if payload.serial is not None:
            model.serial = payload.serial
        if payload.model is not None:
            model.model = payload.model
        if payload.user_id is not None:
            model.user_id = payload.user_id
        try:
            await self._session.commit()
        except IntegrityError as exc:
            await self._session.rollback()
            raise BadRequestError("Device serial already exists or user_id is invalid") from exc
        await self._session.refresh(model)
        features_map = await self._load_features_map([model.id])
        return _to_device_record(model, features_map.get(model.id, []))

    async def delete(self, device_id: UUID) -> IotDeviceRecord | None:
        model = await self._session.get(IotDeviceModel, device_id)
        if model is None:
            return None
        features_map = await self._load_features_map([model.id])
        record = _to_device_record(model, features_map.get(model.id, []))
        await self._session.delete(model)
        await self._session.commit()
        return record

    async def delete_user(self, device_id: UUID, user_id: UUID) -> IotDeviceRecord | None:
        stmt = select(IotDeviceModel).where(
            IotDeviceModel.id == device_id,
            IotDeviceModel.user_id == user_id,
        )
        result = await self._session.execute(stmt)
        model = result.scalar_one_or_none()
        if model is None:
            return None
        model.user_id = None
        await self._session.commit()
        await self._session.refresh(model)
        features_map = await self._load_features_map([model.id])
        return _to_device_record(model, features_map.get(model.id, []))

    async def sync_features(self, device_id: UUID, feature_ids: list[int]) -> None:
        unique_ids = list(dict.fromkeys(feature_ids))
        await self._session.execute(
            delete(DeviceFeatureMappingModel).where(
                DeviceFeatureMappingModel.device_id == device_id
            )
        )
        for fid in unique_ids:
            self._session.add(DeviceFeatureMappingModel(device_id=device_id, feature_id=fid))
        try:
            await self._session.commit()
        except IntegrityError as exc:
            await self._session.rollback()
            raise BadRequestError("One or more feature IDs do not exist") from exc


class SQLAlchemyDeviceSensorRepository:
    """Async SQLAlchemy implementation of DeviceSensorRepositoryProtocol."""

    def __init__(self, session: AsyncSession) -> None:
        self._session = session

    async def find_by_id(self, sensor_id: UUID) -> DeviceSensorRecord | None:
        model = await self._session.get(DeviceSensorModel, sensor_id)
        return _to_sensor_record(model) if model is not None else None

    async def find_by_device(self, device_id: UUID) -> list[DeviceSensorRecord]:
        stmt = (
            select(DeviceSensorModel)
            .where(DeviceSensorModel.device_id == device_id)
            .order_by(DeviceSensorModel.name.asc())
        )
        result = await self._session.execute(stmt)
        return [_to_sensor_record(m) for m in result.scalars().all()]

    async def create(self, device_id: UUID, payload: DeviceSensorCreate) -> DeviceSensorRecord:
        model = DeviceSensorModel(
            id=generate_uuid7(),
            name=payload.name,
            model=payload.model,
            data=payload.data,
            updated_at=datetime.now(UTC),
            device_id=device_id,
        )
        self._session.add(model)
        try:
            await self._session.commit()
        except IntegrityError as exc:
            await self._session.rollback()
            raise BadRequestError("Device not found for sensor creation") from exc
        await self._session.refresh(model)
        return _to_sensor_record(model)

    async def update(
        self, sensor_id: UUID, payload: DeviceSensorUpdate
    ) -> DeviceSensorRecord | None:
        model = await self._session.get(DeviceSensorModel, sensor_id)
        if model is None:
            return None
        if payload.name is not None:
            model.name = payload.name
        if payload.model is not None:
            model.model = payload.model
        if payload.data is not None:
            model.data = payload.data
        model.updated_at = datetime.now(UTC)
        await self._session.commit()
        await self._session.refresh(model)
        return _to_sensor_record(model)

    async def update_telemetry(self, sensor_id: UUID, payload: Any) -> bool:
        stmt = (
            update(DeviceSensorModel)
            .where(DeviceSensorModel.id == sensor_id)
            .values(data=payload, updated_at=datetime.now(UTC))
        )
        result = await self._session.execute(stmt)
        await self._session.commit()
        return bool(getattr(result, "rowcount", 0))

    async def delete(self, sensor_id: UUID) -> DeviceSensorRecord | None:
        model = await self._session.get(DeviceSensorModel, sensor_id)
        if model is None:
            return None
        record = _to_sensor_record(model)
        await self._session.delete(model)
        await self._session.commit()
        return record


class SQLAlchemyDeviceRelayRepository:
    """Async SQLAlchemy implementation of DeviceRelayRepositoryProtocol."""

    def __init__(self, session: AsyncSession) -> None:
        self._session = session

    async def find_by_id(self, relay_id: UUID) -> DeviceRelayRecord | None:
        model = await self._session.get(DeviceRelayModel, relay_id)
        return _to_relay_record(model) if model is not None else None

    async def find_by_device(self, device_id: UUID) -> list[DeviceRelayRecord]:
        stmt = (
            select(DeviceRelayModel)
            .where(DeviceRelayModel.device_id == device_id)
            .order_by(DeviceRelayModel.name.asc())
        )
        result = await self._session.execute(stmt)
        return [_to_relay_record(m) for m in result.scalars().all()]

    async def create(self, device_id: UUID, payload: DeviceRelayCreate) -> DeviceRelayRecord:
        model = DeviceRelayModel(
            id=generate_uuid7(),
            relay=payload.relay,
            name=payload.name,
            description=payload.description,
            status=payload.status,
            is_enable=True if payload.is_enable is None else payload.is_enable,
            device_id=device_id,
        )
        self._session.add(model)
        try:
            await self._session.commit()
        except IntegrityError as exc:
            await self._session.rollback()
            raise BadRequestError("Device not found for relay creation") from exc
        await self._session.refresh(model)
        return _to_relay_record(model)

    async def update(self, relay_id: UUID, payload: DeviceRelayUpdate) -> DeviceRelayRecord | None:
        model = await self._session.get(DeviceRelayModel, relay_id)
        if model is None:
            return None
        if payload.relay is not None:
            model.relay = payload.relay
        if payload.name is not None:
            model.name = payload.name
        if payload.description is not None:
            model.description = payload.description
        if payload.status is not None:
            model.status = payload.status
        if payload.is_enable is not None:
            model.is_enable = payload.is_enable
        model.updated_at = datetime.now(UTC)
        await self._session.commit()
        await self._session.refresh(model)
        return _to_relay_record(model)

    async def update_statuses(self, device_id: UUID, statuses: dict[str, str]) -> int:
        if not statuses:
            return 0
        normalized_statuses = {key.strip().upper(): value for key, value in statuses.items()}
        now = datetime.now(UTC)
        upper_relay = func.upper(DeviceRelayModel.relay)
        status_expr = case(normalized_statuses, value=upper_relay)
        online_expr = case(
            (status_expr == "ON", now),
            else_=DeviceRelayModel.online_at,
        )
        offline_expr = case(
            (status_expr == "OFF", now),
            else_=DeviceRelayModel.offline_at,
        )
        stmt = (
            update(DeviceRelayModel)
            .where(
                DeviceRelayModel.device_id == device_id,
                upper_relay.in_(list(normalized_statuses.keys())),
            )
            .values(
                status=status_expr,
                updated_at=now,
                online_at=online_expr,
                offline_at=offline_expr,
            )
        )
        result = await self._session.execute(stmt)
        await self._session.commit()
        return int(getattr(result, "rowcount", 0) or 0)

    async def delete(self, relay_id: UUID) -> DeviceRelayRecord | None:
        model = await self._session.get(DeviceRelayModel, relay_id)
        if model is None:
            return None
        record = _to_relay_record(model)
        await self._session.delete(model)
        await self._session.commit()
        return record


class SQLAlchemyDeviceSchedulerRepository:
    """Async SQLAlchemy implementation of DeviceSchedulerRepositoryProtocol."""

    def __init__(self, session: AsyncSession) -> None:
        self._session = session

    async def find_by_id(self, scheduler_id: UUID) -> DeviceRelaySchedulerRecord | None:
        model = await self._session.get(DeviceRelaySchedulerModel, scheduler_id)
        return _to_scheduler_record(model) if model is not None else None

    async def find_by_device(self, device_id: UUID) -> list[DeviceRelaySchedulerRecord]:
        stmt = (
            select(DeviceRelaySchedulerModel)
            .where(DeviceRelaySchedulerModel.device_id == device_id)
            .order_by(DeviceRelaySchedulerModel.time.asc())
        )
        result = await self._session.execute(stmt)
        return [_to_scheduler_record(m) for m in result.scalars().all()]

    async def create(
        self,
        device_id: UUID,
        payload: DeviceRelaySchedulerCreate,
        *,
        next_run_at: datetime | None,
    ) -> DeviceRelaySchedulerRecord:
        repeat_values = [day.value for day in payload.repeat] if payload.repeat else []
        model = DeviceRelaySchedulerModel(
            id=generate_uuid7(),
            name=payload.name,
            relay=list(payload.relay),
            status=payload.status,
            time=payload.time,
            duration=1 if payload.duration is None else payload.duration,
            repeat=repeat_values,
            is_enable=True if payload.is_enable is None else payload.is_enable,
            next_run_at=next_run_at,
            device_id=device_id,
        )
        self._session.add(model)
        try:
            await self._session.commit()
        except IntegrityError as exc:
            await self._session.rollback()
            raise BadRequestError("Device not found for scheduler creation") from exc
        await self._session.refresh(model)
        return _to_scheduler_record(model)

    async def update(
        self,
        scheduler_id: UUID,
        payload: DeviceRelaySchedulerUpdate,
        *,
        next_run_at: datetime | None,
        update_next_run_at: bool = False,
    ) -> DeviceRelaySchedulerRecord | None:
        model = await self._session.get(DeviceRelaySchedulerModel, scheduler_id)
        if model is None:
            return None
        if payload.name is not None:
            model.name = payload.name
        if payload.relay is not None:
            model.relay = list(payload.relay)
        if payload.status is not None:
            model.status = payload.status
        if payload.time is not None:
            model.time = payload.time
        if payload.duration is not None:
            model.duration = payload.duration
        if payload.repeat is not None:
            model.repeat = [day.value for day in payload.repeat]
        if payload.is_enable is not None:
            model.is_enable = payload.is_enable
        if update_next_run_at:
            model.next_run_at = next_run_at
        model.updated_at = datetime.now(UTC)
        await self._session.commit()
        await self._session.refresh(model)
        return _to_scheduler_record(model)

    async def delete(self, scheduler_id: UUID) -> DeviceRelaySchedulerRecord | None:
        model = await self._session.get(DeviceRelaySchedulerModel, scheduler_id)
        if model is None:
            return None
        record = _to_scheduler_record(model)
        await self._session.delete(model)
        await self._session.commit()
        return record

    async def claim_due_schedules(
        self, now: datetime, *, limit: int = 100
    ) -> list[DeviceRelaySchedulerRecord]:
        """Atomically claim due schedules with FOR UPDATE SKIP LOCKED and advance next_run_at."""
        stmt = (
            select(DeviceRelaySchedulerModel)
            .where(
                DeviceRelaySchedulerModel.is_enable.is_(True),
                DeviceRelaySchedulerModel.next_run_at.is_not(None),
                DeviceRelaySchedulerModel.next_run_at <= now,
            )
            .order_by(DeviceRelaySchedulerModel.next_run_at.asc())
            .limit(limit)
            .with_for_update(skip_locked=True)
        )
        result = await self._session.execute(stmt)
        models = list(result.scalars().all())
        if not models:
            return []

        claimed: list[DeviceRelaySchedulerRecord] = []
        for model in models:
            repeat_days = _parse_repeat_days(model.repeat)
            is_enable, next_run = compute_next_run_after_execution(
                model.time,
                repeat_days,
                executed_at=now,
            )
            model.last_run_at = now
            model.updated_at = now
            model.is_enable = is_enable
            model.next_run_at = next_run
            claimed.append(_to_scheduler_record(model))

        await self._session.commit()
        return claimed

    async def sync_missing_next_runs(self, now: datetime) -> int:
        """Populate `next_run_at` for enabled rows that lack one (e.g. manual DB inserts)."""
        stmt = (
            select(DeviceRelaySchedulerModel)
            .where(
                DeviceRelaySchedulerModel.is_enable.is_(True),
                DeviceRelaySchedulerModel.next_run_at.is_(None),
            )
            .with_for_update(skip_locked=True)
        )
        result = await self._session.execute(stmt)
        models = list(result.scalars().all())
        if not models:
            return 0
        for model in models:
            repeat_days = _parse_repeat_days(model.repeat)
            model.next_run_at = compute_next_run_at(model.time, repeat_days, now=now)
            model.updated_at = now
        await self._session.commit()
        return len(models)
