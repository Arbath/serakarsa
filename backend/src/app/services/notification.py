import logging
from datetime import UTC, datetime
from uuid import UUID

from app.domain.entities import NotificationRecord
from app.domain.exceptions import BadRequestError, ForbiddenError, NotFoundError
from app.domain.notification import FcmPushProtocol
from app.domain.repositories import (
    DeviceRepositoryProtocol,
    NotificationRepositoryProtocol,
    UserRepositoryProtocol,
)
from app.models.enums import AndroidPriority, ResponseCode
from app.models.notification import AndroidConfig, FcmMessage, Notification
from app.utils.uuid import generate_uuid7

logger = logging.getLogger(__name__)


def _to_notification(record: NotificationRecord) -> Notification:
    return Notification(
        id=record.id,
        user_id=record.user_id,
        type=record.type,
        title=record.title,
        body=record.body,
        image_url=record.image_url,
        data=record.data,
        is_read=record.is_read,
        created_at=record.created_at,
    )


def _merge_notification_data(notif_type: str, data: dict[str, str] | None) -> dict[str, str]:
    merged = dict(data) if data else {}
    merged["type"] = notif_type
    return merged


class NotificationService:
    """Business logic for in-app notifications and Google FCM push delivery."""

    def __init__(
        self,
        *,
        notification_repo: NotificationRepositoryProtocol,
        device_repo: DeviceRepositoryProtocol,
        user_repo: UserRepositoryProtocol,
        fcm_push: FcmPushProtocol,
    ) -> None:
        self._notification_repo = notification_repo
        self._device_repo = device_repo
        self._user_repo = user_repo
        self._fcm_push = fcm_push

    async def list_notifications(self, user_id: UUID) -> list[Notification]:
        records = await self._notification_repo.list_by_user(user_id)
        return [_to_notification(record) for record in records]

    async def get_notification(self, notif_id: UUID, actor_user_id: UUID) -> Notification:
        record = await self._notification_repo.find_by_id(notif_id)
        if record is None:
            raise NotFoundError("Data tidak ditemukan")
        if record.user_id != actor_user_id:
            raise ForbiddenError("Anda tidak dapat melihat notifikasi milik user lain!")

        if not record.is_read:
            updated = await self._notification_repo.mark_read(notif_id)
            if updated is not None:
                record = updated
        return _to_notification(record)

    async def mark_as_read(self, notif_id: UUID, actor_user_id: UUID) -> Notification:
        record = await self._notification_repo.find_by_id(notif_id)
        if record is None:
            raise NotFoundError("Data tidak ditemukan")
        if record.user_id != actor_user_id:
            raise ForbiddenError("Anda tidak dapat mengubah notifikasi milik user lain!")

        updated = await self._notification_repo.mark_read(notif_id)
        if updated is None:
            raise NotFoundError("Data tidak ditemukan")
        return _to_notification(updated)

    async def mark_all_as_read(self, user_id: UUID) -> None:
        await self._notification_repo.mark_all_read(user_id)

    async def delete_notification(self, notif_id: UUID, actor_user_id: UUID) -> Notification:
        record = await self._notification_repo.find_by_id(notif_id)
        if record is None:
            raise NotFoundError("Data tidak ditemukan")
        if record.user_id != actor_user_id:
            raise ForbiddenError("Hanya pemilik notifikasi yang dapat menghapus notifikasi!")

        deleted = await self._notification_repo.delete(notif_id)
        if deleted is None:
            raise NotFoundError("Data tidak ditemukan")
        return _to_notification(deleted)

    async def create_user_notification(
        self,
        user_id: UUID,
        payload: FcmMessage,
    ) -> Notification:
        user = await self._user_repo.find_by_id(user_id)
        if user is None:
            raise NotFoundError("Data tidak ditemukan")

        merged_data = _merge_notification_data(payload.type, payload.data)
        now = datetime.now(UTC)
        created = await self._notification_repo.create(
            NotificationRecord(
                id=generate_uuid7(),
                user_id=user.id,
                type=payload.type,
                title=payload.notification.title,
                body=payload.notification.body,
                image_url=payload.notification.image_url,
                data=merged_data,
                is_read=False,
                created_at=now,
            )
        )

        tokens: list[str]
        if payload.token and payload.token.strip():
            tokens = [payload.token.strip()]
        else:
            devices = await self._device_repo.list_by_user(user.id)
            tokens = [device.fcm_token for device in devices if device.fcm_token]

        if tokens:
            try:
                await self._fcm_push.send_to_tokens(
                    tokens=tokens,
                    title=created.title,
                    body=created.body,
                    image_url=created.image_url,
                    data=merged_data,
                    android=payload.android,
                )
            except Exception:
                logger.exception("Failed to send FCM push notification to user %s", user.id)

        return _to_notification(created)

    async def broadcast_topic_notification(self, payload: FcmMessage) -> str:
        topic = (payload.topic or "").strip()
        if not topic:
            raise BadRequestError(
                "Field 'topic' wajib diisi untuk notifikasi broadcast!",
                code=ResponseCode.VALIDATION_ERROR,
            )

        merged_data = _merge_notification_data(payload.type, payload.data)
        await self._fcm_push.send_to_topic(
            topic=topic,
            title=payload.notification.title,
            body=payload.notification.body,
            image_url=payload.notification.image_url,
            data=merged_data,
            android=payload.android,
        )

        users = await self._user_repo.list_all()
        now = datetime.now(UTC)
        records = [
            NotificationRecord(
                id=generate_uuid7(),
                user_id=user.id,
                type=payload.type,
                title=payload.notification.title,
                body=payload.notification.body,
                image_url=payload.notification.image_url,
                data=dict(merged_data),
                is_read=False,
                created_at=now,
            )
            for user in users
        ]
        created_count = await self._notification_repo.create_many(records)
        return f"Notifikasi berhasil dikirim ke semua user ('{created_count}' notifikasi dibuat)!"

    async def send_system_notification(
        self,
        *,
        user_id: UUID,
        notif_type: str,
        title: str,
        body: str,
        data: dict[str, str] | None = None,
    ) -> None:
        merged_data = _merge_notification_data(notif_type, data)
        now = datetime.now(UTC)
        try:
            await self._notification_repo.create(
                NotificationRecord(
                    id=generate_uuid7(),
                    user_id=user_id,
                    type=notif_type,
                    title=title,
                    body=body,
                    image_url=None,
                    data=merged_data,
                    is_read=False,
                    created_at=now,
                )
            )
            devices = await self._device_repo.list_by_user(user_id)
            tokens = [device.fcm_token for device in devices if device.fcm_token]
            if tokens:
                await self._fcm_push.send_to_tokens(
                    tokens=tokens,
                    title=title,
                    body=body,
                    data=merged_data,
                    android=AndroidConfig(priority=AndroidPriority.HIGH),
                )
        except Exception:
            logger.exception(
                "Failed to dispatch system notification %r for user %s",
                notif_type,
                user_id,
            )
