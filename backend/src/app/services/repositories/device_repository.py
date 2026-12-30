from uuid import UUID

from sqlalchemy import select
from sqlalchemy.ext.asyncio import AsyncSession

from app.domain.entities import DeviceRecord
from app.models.db.device import DeviceModel


def _to_record(model: DeviceModel) -> DeviceRecord:
    return DeviceRecord(
        id=model.id,
        user_id=model.user_id,
        name=model.name,
        fcm_token=model.fcm_token,
        platform=model.platform,
        updated_at=model.updated_at,
    )


class SQLAlchemyDeviceRepository:
    """Async SQLAlchemy implementation of DeviceRepositoryProtocol."""

    def __init__(self, session: AsyncSession) -> None:
        self._session = session

    async def list_by_user(self, user_id: UUID) -> list[DeviceRecord]:
        stmt = (
            select(DeviceModel)
            .where(DeviceModel.user_id == user_id)
            .order_by(DeviceModel.updated_at.desc())
        )
        result = await self._session.execute(stmt)
        return [_to_record(model) for model in result.scalars().all()]

    async def find_by_id(self, device_id: UUID) -> DeviceRecord | None:
        model = await self._session.get(DeviceModel, device_id)
        return _to_record(model) if model is not None else None

    async def upsert_by_fcm_token(self, device: DeviceRecord) -> DeviceRecord:
        stmt = select(DeviceModel).where(DeviceModel.fcm_token == device.fcm_token)
        result = await self._session.execute(stmt)
        existing = result.scalar_one_or_none()

        if existing is not None:
            existing.user_id = device.user_id
            existing.name = device.name
            existing.platform = device.platform
            existing.updated_at = device.updated_at
            await self._session.commit()
            await self._session.refresh(existing)
            return _to_record(existing)

        model = DeviceModel(
            id=device.id,
            user_id=device.user_id,
            name=device.name,
            fcm_token=device.fcm_token,
            platform=device.platform,
            updated_at=device.updated_at,
        )
        self._session.add(model)
        await self._session.commit()
        await self._session.refresh(model)
        return _to_record(model)

    async def delete(self, device_id: UUID) -> DeviceRecord | None:
        model = await self._session.get(DeviceModel, device_id)
        if model is None:
            return None
        record = _to_record(model)
        await self._session.delete(model)
        await self._session.commit()
        return record
