from typing import Protocol
from uuid import UUID

from app.models.device import CreateDeviceUser, DeviceUser


class DeviceServiceProtocol(Protocol):
    """Contract for managing user FCM devices."""

    async def list_devices(self, user_id: UUID) -> list[DeviceUser]: ...

    async def register_device(self, user_id: UUID, payload: CreateDeviceUser) -> DeviceUser: ...

    async def get_device(self, device_id: UUID, actor_user_id: UUID) -> DeviceUser: ...

    async def delete_device(self, device_id: UUID, actor_user_id: UUID) -> DeviceUser: ...
