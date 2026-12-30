from uuid import UUID

from sqlalchemy import select, update
from sqlalchemy.ext.asyncio import AsyncSession

from app.domain.entities import NotificationRecord
from app.models.db.notification import NotificationModel


def _to_record(model: NotificationModel) -> NotificationRecord:
    return NotificationRecord(
        id=model.id,
        user_id=model.user_id,
        type=model.type,
        title=model.title,
        body=model.body,
        image_url=model.image_url,
        data=dict(model.data) if model.data is not None else None,
        is_read=model.is_read,
        created_at=model.created_at,
    )


class SQLAlchemyNotificationRepository:
    """Async SQLAlchemy implementation of NotificationRepositoryProtocol."""

    def __init__(self, session: AsyncSession) -> None:
        self._session = session

    async def list_by_user(self, user_id: UUID) -> list[NotificationRecord]:
        stmt = (
            select(NotificationModel)
            .where(NotificationModel.user_id == user_id)
            .order_by(NotificationModel.created_at.desc())
        )
        result = await self._session.execute(stmt)
        return [_to_record(model) for model in result.scalars().all()]

    async def find_by_id(self, notif_id: UUID) -> NotificationRecord | None:
        model = await self._session.get(NotificationModel, notif_id)
        return _to_record(model) if model is not None else None

    async def create(self, notification: NotificationRecord) -> NotificationRecord:
        model = NotificationModel(
            id=notification.id,
            user_id=notification.user_id,
            type=notification.type,
            title=notification.title,
            body=notification.body,
            image_url=notification.image_url,
            data=notification.data,
            is_read=notification.is_read,
            created_at=notification.created_at,
        )
        self._session.add(model)
        await self._session.commit()
        await self._session.refresh(model)
        return _to_record(model)

    async def create_many(self, notifications: list[NotificationRecord]) -> int:
        if not notifications:
            return 0
        models = [
            NotificationModel(
                id=item.id,
                user_id=item.user_id,
                type=item.type,
                title=item.title,
                body=item.body,
                image_url=item.image_url,
                data=item.data,
                is_read=item.is_read,
                created_at=item.created_at,
            )
            for item in notifications
        ]
        self._session.add_all(models)
        await self._session.commit()
        return len(models)

    async def mark_read(self, notif_id: UUID) -> NotificationRecord | None:
        model = await self._session.get(NotificationModel, notif_id)
        if model is None:
            return None
        if not model.is_read:
            model.is_read = True
            await self._session.commit()
            await self._session.refresh(model)
        return _to_record(model)

    async def mark_all_read(self, user_id: UUID) -> int:
        stmt = (
            update(NotificationModel)
            .where(
                NotificationModel.user_id == user_id,
                NotificationModel.is_read.is_(False),
            )
            .values(is_read=True)
        )
        result = await self._session.execute(stmt)
        await self._session.commit()
        return int(getattr(result, "rowcount", 0) or 0)

    async def delete(self, notif_id: UUID) -> NotificationRecord | None:
        model = await self._session.get(NotificationModel, notif_id)
        if model is None:
            return None
        record = _to_record(model)
        await self._session.delete(model)
        await self._session.commit()
        return record
