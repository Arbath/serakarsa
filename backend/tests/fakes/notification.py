from dataclasses import replace
from uuid import UUID

from app.domain.entities import DeviceRecord, NotificationRecord
from app.models.notification import AndroidConfig


class FakeNotificationRepository:
    """In-memory implementation of NotificationRepositoryProtocol."""

    def __init__(self) -> None:
        self._items: dict[UUID, NotificationRecord] = {}

    async def list_by_user(self, user_id: UUID) -> list[NotificationRecord]:
        items = [item for item in self._items.values() if item.user_id == user_id]
        items.sort(key=lambda item: item.created_at, reverse=True)
        return [replace(item, data=dict(item.data) if item.data else None) for item in items]

    async def find_by_id(self, notif_id: UUID) -> NotificationRecord | None:
        item = self._items.get(notif_id)
        if item is None:
            return None
        return replace(item, data=dict(item.data) if item.data else None)

    async def create(self, notification: NotificationRecord) -> NotificationRecord:
        stored = replace(notification, data=dict(notification.data) if notification.data else None)
        self._items[stored.id] = stored
        return replace(stored, data=dict(stored.data) if stored.data else None)

    async def create_many(self, notifications: list[NotificationRecord]) -> int:
        for item in notifications:
            await self.create(item)
        return len(notifications)

    async def mark_read(self, notif_id: UUID) -> NotificationRecord | None:
        item = self._items.get(notif_id)
        if item is None:
            return None
        item.is_read = True
        return replace(item, data=dict(item.data) if item.data else None)

    async def mark_all_read(self, user_id: UUID) -> int:
        count = 0
        for item in self._items.values():
            if item.user_id == user_id and not item.is_read:
                item.is_read = True
                count += 1
        return count

    async def delete(self, notif_id: UUID) -> NotificationRecord | None:
        removed = self._items.pop(notif_id, None)
        if removed is None:
            return None
        return replace(removed, data=dict(removed.data) if removed.data else None)


class FakeDeviceRepository:
    """In-memory implementation of DeviceRepositoryProtocol."""

    def __init__(self) -> None:
        self._items: dict[UUID, DeviceRecord] = {}

    async def list_by_user(self, user_id: UUID) -> list[DeviceRecord]:
        items = [item for item in self._items.values() if item.user_id == user_id]
        items.sort(key=lambda item: item.updated_at, reverse=True)
        return [replace(item) for item in items]

    async def find_by_id(self, device_id: UUID) -> DeviceRecord | None:
        item = self._items.get(device_id)
        return replace(item) if item is not None else None

    async def upsert_by_fcm_token(self, device: DeviceRecord) -> DeviceRecord:
        for existing in self._items.values():
            if existing.fcm_token == device.fcm_token:
                existing.user_id = device.user_id
                existing.name = device.name
                existing.platform = device.platform
                existing.updated_at = device.updated_at
                return replace(existing)
        stored = replace(device)
        self._items[stored.id] = stored
        return replace(stored)

    async def delete(self, device_id: UUID) -> DeviceRecord | None:
        removed = self._items.pop(device_id, None)
        return replace(removed) if removed is not None else None


class FakeFcmPushService:
    """In-memory implementation of FcmPushProtocol capturing sent pushes."""

    def __init__(self) -> None:
        self.token_pushes: list[dict[str, object]] = []
        self.topic_pushes: list[dict[str, object]] = []

    async def send_to_tokens(
        self,
        *,
        tokens: list[str],
        title: str,
        body: str,
        image_url: str | None = None,
        data: dict[str, str] | None = None,
        android: AndroidConfig | None = None,
    ) -> int:
        self.token_pushes.append(
            {
                "tokens": list(tokens),
                "title": title,
                "body": body,
                "image_url": image_url,
                "data": dict(data) if data else None,
                "android": android,
            }
        )
        return len(tokens)

    async def send_to_topic(
        self,
        *,
        topic: str,
        title: str,
        body: str,
        image_url: str | None = None,
        data: dict[str, str] | None = None,
        android: AndroidConfig | None = None,
    ) -> str | None:
        self.topic_pushes.append(
            {
                "topic": topic,
                "title": title,
                "body": body,
                "image_url": image_url,
                "data": dict(data) if data else None,
                "android": android,
            }
        )
        return f"projects/test/messages/{len(self.topic_pushes)}"
