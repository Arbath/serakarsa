import logging
from uuid import UUID

from app.domain.exceptions import BadRequestError, NotFoundError
from app.domain.iot_device import (
    DeviceFeatureRecord,
    DeviceFeatureRepositoryProtocol,
    DeviceRelayRecord,
    DeviceRelayRepositoryProtocol,
    DeviceRelaySchedulerRecord,
    DeviceSchedulerRepositoryProtocol,
    DeviceSensorRecord,
    DeviceSensorRepositoryProtocol,
    IotDeviceRecord,
    IotDeviceRepositoryProtocol,
    MqttPublisherProtocol,
)
from app.models.auth import AuthenticatedUser
from app.models.enums import RoleUsers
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
from app.utils.scheduler import compute_next_run_at

logger = logging.getLogger(__name__)


def _to_feature(record: DeviceFeatureRecord) -> DeviceFeature:
    return DeviceFeature(
        id=record.id,
        name=record.name,
        description=record.description,
        created_at=record.created_at,
    )


def _to_device(record: IotDeviceRecord) -> IotDeviceResponse:
    return IotDeviceResponse(
        id=record.id,
        name=record.name,
        serial=record.serial,
        model=record.model,
        feature=list(record.feature),
        user_id=record.user_id,
        created_at=record.created_at,
    )


def _to_sensor(record: DeviceSensorRecord) -> DeviceSensor:
    return DeviceSensor(
        id=record.id,
        name=record.name,
        model=record.model,
        data=record.data,
        updated_at=record.updated_at,
        device_id=record.device_id,
    )


def _to_relay(record: DeviceRelayRecord) -> DeviceRelay:
    return DeviceRelay(
        id=record.id,
        relay=record.relay,
        name=record.name,
        description=record.description,
        status=record.status,
        is_enable=record.is_enable,
        online_at=record.online_at,
        offline_at=record.offline_at,
        updated_at=record.updated_at,
        device_id=record.device_id,
    )


def _to_scheduler(record: DeviceRelaySchedulerRecord) -> DeviceRelayScheduler:
    return DeviceRelayScheduler(
        id=record.id,
        name=record.name,
        relay=list(record.relay),
        status=record.status,
        time=record.time,
        duration=record.duration,
        repeat=list(record.repeat),
        is_enable=record.is_enable,
        next_run_at=record.next_run_at,
        last_run_at=record.last_run_at,
        updated_at=record.updated_at,
        created_at=record.created_at,
        device_id=record.device_id,
    )


class IotDeviceService:
    """Business logic for IoT devices, features, sensors, relays, schedulers, and streams."""

    def __init__(
        self,
        *,
        feature_repo: DeviceFeatureRepositoryProtocol,
        device_repo: IotDeviceRepositoryProtocol,
        sensor_repo: DeviceSensorRepositoryProtocol,
        relay_repo: DeviceRelayRepositoryProtocol,
        scheduler_repo: DeviceSchedulerRepositoryProtocol,
        mqtt_publisher: MqttPublisherProtocol,
    ) -> None:
        self._feature_repo = feature_repo
        self._device_repo = device_repo
        self._sensor_repo = sensor_repo
        self._relay_repo = relay_repo
        self._scheduler_repo = scheduler_repo
        self._mqtt_publisher = mqtt_publisher

    # ------------------------------------------------------------------
    # Features (Admin)
    # ------------------------------------------------------------------

    async def get_all_feature(self) -> list[DeviceFeature]:
        records = await self._feature_repo.find_all()
        return [_to_feature(record) for record in records]

    async def get_one_feature(self, feature_id: int) -> DeviceFeature:
        record = await self._feature_repo.find_by_id(feature_id)
        if record is None:
            raise NotFoundError("Data tidak ditemukan")
        return _to_feature(record)

    async def add_feature(self, payload: DeviceFeatureCreate) -> DeviceFeature:
        record = await self._feature_repo.create(payload)
        return _to_feature(record)

    async def update_feature(self, feature_id: int, payload: DeviceFeatureUpdate) -> DeviceFeature:
        record = await self._feature_repo.update(feature_id, payload)
        if record is None:
            raise NotFoundError("Data tidak ditemukan")
        return _to_feature(record)

    async def delete_feature(self, feature_id: int) -> DeviceFeature:
        record = await self._feature_repo.delete(feature_id)
        if record is None:
            raise NotFoundError("Data tidak ditemukan")
        return _to_feature(record)

    # ------------------------------------------------------------------
    # Devices (Admin & User)
    # ------------------------------------------------------------------

    async def get_all_device(self) -> list[IotDeviceResponse]:
        records = await self._device_repo.find_all()
        return [_to_device(record) for record in records]

    async def get_user_all_device(self, user: AuthenticatedUser) -> list[IotDeviceResponse]:
        records = await self._device_repo.find_all_user(user.user_id)
        return [_to_device(record) for record in records]

    async def get_one_device(self, device_id: UUID, user: AuthenticatedUser) -> IotDeviceResponse:
        if user.role == RoleUsers.USER:
            record = await self._device_repo.find_user_by_id(device_id, user.user_id)
        else:
            record = await self._device_repo.find_by_id(device_id)
        if record is None:
            raise NotFoundError("Device Not Found!")
        return _to_device(record)

    async def add_device(self, payload: IotDeviceCreate) -> IotDeviceResponse:
        created = await self._device_repo.create(payload)
        feature_ids = payload.feature or []
        if feature_ids:
            await self._device_repo.sync_features(created.id, feature_ids)
            refreshed = await self._device_repo.find_by_id(created.id)
            if refreshed is not None:
                return _to_device(refreshed)
        return _to_device(created)

    async def update_device(
        self, device_id: UUID, payload: IotDeviceUpdate, user: AuthenticatedUser
    ) -> IotDeviceResponse:
        device = await self._device_repo.find_by_id(device_id)
        if device is None:
            raise NotFoundError("Device Not Found!")

        if user.role == RoleUsers.USER:
            if device.user_id != user.user_id:
                raise NotFoundError("Device Not Found!")
            restricted_payload = IotDeviceUpdate(name=payload.name)
            updated = await self._device_repo.update(device_id, restricted_payload)
        else:
            if payload.feature is not None:
                await self._device_repo.sync_features(device_id, payload.feature)
            updated = await self._device_repo.update(device_id, payload)

        if updated is None:
            raise NotFoundError("Device Not Found!")
        return _to_device(updated)

    async def delete_device(self, device_id: UUID) -> IotDeviceResponse:
        deleted = await self._device_repo.delete(device_id)
        if deleted is None:
            raise NotFoundError("Device Not Found!")
        return _to_device(deleted)

    async def delete_user(self, device_id: UUID, user: AuthenticatedUser) -> IotDeviceResponse:
        unbound = await self._device_repo.delete_user(device_id, user.user_id)
        if unbound is None:
            raise NotFoundError("Device Not Found!")
        return _to_device(unbound)

    # ------------------------------------------------------------------
    # Sensors
    # ------------------------------------------------------------------

    async def get_all_sensor(self, device_id: UUID) -> list[DeviceSensor]:
        records = await self._sensor_repo.find_by_device(device_id)
        return [_to_sensor(record) for record in records]

    async def get_all_sensor_user(
        self, device_id: UUID, user: AuthenticatedUser
    ) -> list[DeviceSensor]:
        await self.get_one_device(device_id, user)
        records = await self._sensor_repo.find_by_device(device_id)
        return [_to_sensor(record) for record in records]

    async def add_sensor(self, device_id: UUID, payload: DeviceSensorCreate) -> DeviceSensor:
        device = await self._device_repo.find_by_id(device_id)
        if device is None:
            raise NotFoundError("Device Not Found!")
        record = await self._sensor_repo.create(device_id, payload)
        return _to_sensor(record)

    async def update_sensor(
        self,
        device_id: UUID,
        sensor_id: UUID,
        user: AuthenticatedUser,
        payload: DeviceSensorUpdate,
    ) -> DeviceSensor:
        device = await self._device_repo.find_by_id(device_id)
        if device is None:
            raise NotFoundError("Device Not Found!")
        if user.role == RoleUsers.USER and device.user_id != user.user_id:
            raise NotFoundError("Device Not Found!")

        existing = await self._sensor_repo.find_by_id(sensor_id)
        if existing is None or existing.device_id != device_id:
            raise NotFoundError("Data tidak ditemukan")

        effective_payload = (
            DeviceSensorUpdate(name=payload.name) if user.role == RoleUsers.USER else payload
        )
        updated = await self._sensor_repo.update(sensor_id, effective_payload)
        if updated is None:
            raise NotFoundError("Data tidak ditemukan")
        return _to_sensor(updated)

    async def delete_sensor(self, sensor_id: UUID) -> DeviceSensor:
        deleted = await self._sensor_repo.delete(sensor_id)
        if deleted is None:
            raise NotFoundError("Data tidak ditemukan")
        return _to_sensor(deleted)

    # ------------------------------------------------------------------
    # Relays & Commands
    # ------------------------------------------------------------------

    async def get_all_relay(self, device_id: UUID, user: AuthenticatedUser) -> list[DeviceRelay]:
        await self.get_one_device(device_id, user)
        records = await self._relay_repo.find_by_device(device_id)
        return [_to_relay(record) for record in records]

    async def get_one_relay(
        self, device_id: UUID, relay_id: UUID, user: AuthenticatedUser
    ) -> DeviceRelay:
        await self.get_one_device(device_id, user)
        record = await self._relay_repo.find_by_id(relay_id)
        if record is None or record.device_id != device_id:
            raise NotFoundError("Data tidak ditemukan")
        return _to_relay(record)

    async def add_relay(self, device_id: UUID, payload: DeviceRelayCreate) -> DeviceRelay:
        device = await self._device_repo.find_by_id(device_id)
        if device is None:
            raise NotFoundError("Device Not Found!")
        record = await self._relay_repo.create(device_id, payload)
        return _to_relay(record)

    async def update_relay(
        self,
        device_id: UUID,
        relay_id: UUID,
        user: AuthenticatedUser,
        payload: DeviceRelayUpdate,
    ) -> DeviceRelay:
        device = await self._device_repo.find_by_id(device_id)
        if device is None:
            raise NotFoundError("Device Not Found!")
        if user.role == RoleUsers.USER and device.user_id != user.user_id:
            raise NotFoundError("Device Not Found!")

        existing = await self._relay_repo.find_by_id(relay_id)
        if existing is None or existing.device_id != device_id:
            raise NotFoundError("Data tidak ditemukan")

        effective_payload = (
            DeviceRelayUpdate(name=payload.name, description=payload.description)
            if user.role == RoleUsers.USER
            else payload
        )
        updated = await self._relay_repo.update(relay_id, effective_payload)
        if updated is None:
            raise NotFoundError("Data tidak ditemukan")
        return _to_relay(updated)

    async def delete_relay(self, relay_id: UUID) -> DeviceRelay:
        deleted = await self._relay_repo.delete(relay_id)
        if deleted is None:
            raise NotFoundError("Data tidak ditemukan")
        return _to_relay(deleted)

    async def control_relay(
        self, device_id: UUID, user: AuthenticatedUser, payload: DeviceRelayCommand
    ) -> DeviceRelayCommand:
        await self.get_one_device(device_id, user)
        command_payload = payload.to_mqtt_payload()
        topic = f"device/{device_id}/relay/command"
        try:
            await self._mqtt_publisher.publish(topic, command_payload)
        except Exception as exc:
            logger.exception("Failed publishing relay command to %s", topic)
            raise BadRequestError("Gagal mengirim perintah ke MQTT broker") from exc

        logger.info("Published relay command to %s: %r", topic, command_payload)
        return payload

    # ------------------------------------------------------------------
    # DB-Synced Relay Schedulers (consumed by Celery Beat + Worker)
    # ------------------------------------------------------------------

    async def get_all_scheduler(
        self, device_id: UUID, user: AuthenticatedUser
    ) -> list[DeviceRelayScheduler]:
        await self.get_one_device(device_id, user)
        records = await self._scheduler_repo.find_by_device(device_id)
        return [_to_scheduler(record) for record in records]

    async def get_one_scheduler(
        self, device_id: UUID, scheduler_id: UUID, user: AuthenticatedUser
    ) -> DeviceRelayScheduler:
        await self.get_one_device(device_id, user)
        record = await self._scheduler_repo.find_by_id(scheduler_id)
        if record is None or record.device_id != device_id:
            raise NotFoundError("Data tidak ditemukan")
        return _to_scheduler(record)

    async def add_scheduler(
        self,
        device_id: UUID,
        payload: DeviceRelaySchedulerCreate,
        user: AuthenticatedUser,
    ) -> DeviceRelayScheduler:
        await self.get_one_device(device_id, user)
        is_enable = True if payload.is_enable is None else payload.is_enable
        repeat = payload.repeat or []
        next_run_at = compute_next_run_at(payload.time, repeat) if is_enable else None
        record = await self._scheduler_repo.create(
            device_id,
            payload,
            next_run_at=next_run_at,
        )
        return _to_scheduler(record)

    async def update_scheduler(
        self,
        device_id: UUID,
        scheduler_id: UUID,
        payload: DeviceRelaySchedulerUpdate,
        user: AuthenticatedUser,
    ) -> DeviceRelayScheduler:
        await self.get_one_device(device_id, user)
        existing = await self._scheduler_repo.find_by_id(scheduler_id)
        if existing is None or existing.device_id != device_id:
            raise NotFoundError("Data tidak ditemukan")

        effective_time = payload.time if payload.time is not None else existing.time
        effective_repeat = payload.repeat if payload.repeat is not None else existing.repeat
        effective_enable = (
            payload.is_enable if payload.is_enable is not None else existing.is_enable
        )

        schedule_changed = (
            payload.time is not None
            or payload.repeat is not None
            or payload.is_enable is not None
            or (effective_enable and existing.next_run_at is None)
        )
        next_run_at = (
            compute_next_run_at(effective_time, effective_repeat) if effective_enable else None
        )

        updated = await self._scheduler_repo.update(
            scheduler_id,
            payload,
            next_run_at=next_run_at,
            update_next_run_at=schedule_changed,
        )
        if updated is None:
            raise NotFoundError("Data tidak ditemukan")
        return _to_scheduler(updated)

    async def delete_scheduler(
        self, device_id: UUID, scheduler_id: UUID, user: AuthenticatedUser
    ) -> DeviceRelayScheduler:
        await self.get_one_device(device_id, user)
        existing = await self._scheduler_repo.find_by_id(scheduler_id)
        if existing is None or existing.device_id != device_id:
            raise NotFoundError("Data tidak ditemukan")
        deleted = await self._scheduler_repo.delete(scheduler_id)
        if deleted is None:
            raise NotFoundError("Data tidak ditemukan")
        return _to_scheduler(deleted)

    # ------------------------------------------------------------------
    # Streaming (SSE & WebSocket topic authorization)
    # ------------------------------------------------------------------

    async def stream_sensor(self, device_id: UUID, sensor_id: UUID, user: AuthenticatedUser) -> str:
        await self.get_one_device(device_id, user)
        sensor = await self._sensor_repo.find_by_id(sensor_id)
        if sensor is None or sensor.device_id != device_id:
            raise NotFoundError("Data tidak ditemukan")
        return f"device/{device_id}/sensor/{sensor_id}/telemetry"

    async def stream_device_ws(self, device_id: UUID, user: AuthenticatedUser) -> tuple[str, str]:
        await self.get_one_device(device_id, user)
        listen_topic = f"device/{device_id}/telemetry"
        publish_topic = f"device/{device_id}/relay"
        return listen_topic, publish_topic
