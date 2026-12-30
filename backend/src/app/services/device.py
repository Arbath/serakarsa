from datetime import UTC, datetime
from uuid import UUID

from app.domain.entities import DeviceRecord
from app.domain.exceptions import BadRequestError, ForbiddenError, NotFoundError
from app.domain.repositories import DeviceRepositoryProtocol, UserRepositoryProtocol
from app.models.device import CreateDeviceUser, DeviceUser
from app.models.enums import ResponseCode
from app.utils.uuid import generate_uuid7


def _to_device_user(record: DeviceRecord) -> DeviceUser:
    return DeviceUser(
        id=record.id,
        user_id=record.user_id,
        name=record.name,
        fcm_token=record.fcm_token,
        platform=record.platform,
        updated_at=record.updated_at,
    )


class DeviceService:
    """Business logic for registering and managing user FCM devices."""

    def __init__(
        self,
        *,
        device_repo: DeviceRepositoryProtocol,
        user_repo: UserRepositoryProtocol,
    ) -> None:
        self._device_repo = device_repo
        self._user_repo = user_repo

    async def list_devices(self, user_id: UUID) -> list[DeviceUser]:
        records = await self._device_repo.list_by_user(user_id)
        return [_to_device_user(record) for record in records]

    async def register_device(self, user_id: UUID, payload: CreateDeviceUser) -> DeviceUser:
        user = await self._user_repo.find_by_id(user_id)
        if user is None:
            raise BadRequestError(
                "User ID yang Anda masukkan tidak valid/tidak ditemukan!",
                code=ResponseCode.VALIDATION_ERROR,
            )

        now = datetime.now(UTC)
        saved = await self._device_repo.upsert_by_fcm_token(
            DeviceRecord(
                id=generate_uuid7(),
                user_id=user.id,
                name=payload.name,
                fcm_token=payload.fcm_token,
                platform=payload.platform,
                updated_at=now,
            )
        )
        return _to_device_user(saved)

    async def get_device(self, device_id: UUID, actor_user_id: UUID) -> DeviceUser:
        record = await self._device_repo.find_by_id(device_id)
        if record is None:
            raise NotFoundError("Data tidak ditemukan")
        if record.user_id != actor_user_id:
            raise ForbiddenError("Anda tidak dapat melihat device milik user lain!")
        return _to_device_user(record)

    async def delete_device(self, device_id: UUID, actor_user_id: UUID) -> DeviceUser:
        record = await self._device_repo.find_by_id(device_id)
        if record is None:
            raise NotFoundError("Data tidak ditemukan")
        if record.user_id != actor_user_id:
            raise ForbiddenError("Anda tidak dapat menghapus device milik user lain!")

        deleted = await self._device_repo.delete(device_id)
        if deleted is None:
            raise NotFoundError("Data tidak ditemukan")
        return _to_device_user(deleted)
