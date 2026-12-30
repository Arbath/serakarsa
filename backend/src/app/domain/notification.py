from typing import Protocol
from uuid import UUID

from app.models.notification import AndroidConfig, FcmMessage, Notification


class FcmPushProtocol(Protocol):
    """Contract for dispatching push notifications through Google FCM."""

    async def send_to_tokens(
        self,
        *,
        tokens: list[str],
        title: str,
        body: str,
        image_url: str | None = None,
        data: dict[str, str] | None = None,
        android: AndroidConfig | None = None,
    ) -> int: ...

    async def send_to_topic(
        self,
        *,
        topic: str,
        title: str,
        body: str,
        image_url: str | None = None,
        data: dict[str, str] | None = None,
        android: AndroidConfig | None = None,
    ) -> str | None: ...


class NotificationServiceProtocol(Protocol):
    """Contract for user notifications and FCM push dispatch."""

    async def list_notifications(self, user_id: UUID) -> list[Notification]: ...

    async def get_notification(self, notif_id: UUID, actor_user_id: UUID) -> Notification: ...

    async def mark_as_read(self, notif_id: UUID, actor_user_id: UUID) -> Notification: ...

    async def mark_all_as_read(self, user_id: UUID) -> None: ...

    async def delete_notification(self, notif_id: UUID, actor_user_id: UUID) -> Notification: ...

    async def create_user_notification(
        self,
        user_id: UUID,
        payload: FcmMessage,
    ) -> Notification: ...

    async def broadcast_topic_notification(self, payload: FcmMessage) -> str: ...

    async def send_system_notification(
        self,
        *,
        user_id: UUID,
        notif_type: str,
        title: str,
        body: str,
        data: dict[str, str] | None = None,
    ) -> None: ...
