from uuid import UUID

from sqlalchemy import select
from sqlalchemy.ext.asyncio import AsyncSession

from app.domain.entities import UserRecord
from app.models.db.user import UserModel


def _to_record(model: UserModel) -> UserRecord:
    return UserRecord(
        id=model.id,
        first_name=model.first_name,
        last_name=model.last_name,
        email=model.email,
        password_hash=model.password_hash,
        gender=model.gender,
        birthday=model.birthday,
        phone_number=model.phone_number,
        address=model.address,
        role=model.role,
        status=model.status,
        created_at=model.created_at,
        updated_at=model.updated_at,
    )


class SQLAlchemyUserRepository:
    """Async SQLAlchemy implementation of UserRepositoryProtocol."""

    def __init__(self, session: AsyncSession) -> None:
        self._session = session

    async def find_by_id(self, user_id: UUID) -> UserRecord | None:
        model = await self._session.get(UserModel, user_id)
        return _to_record(model) if model is not None else None

    async def find_by_email(self, email: str) -> UserRecord | None:
        stmt = select(UserModel).where(UserModel.email == email.lower())
        result = await self._session.execute(stmt)
        model = result.scalar_one_or_none()
        return _to_record(model) if model is not None else None

    async def list_all(self) -> list[UserRecord]:
        stmt = select(UserModel).order_by(UserModel.created_at.desc())
        result = await self._session.execute(stmt)
        return [_to_record(model) for model in result.scalars().all()]

    async def create(self, user: UserRecord) -> UserRecord:
        model = UserModel(
            id=user.id,
            first_name=user.first_name,
            last_name=user.last_name,
            email=user.email.lower(),
            password_hash=user.password_hash,
            gender=user.gender,
            birthday=user.birthday,
            phone_number=user.phone_number,
            address=user.address,
            role=user.role,
            status=user.status,
            created_at=user.created_at,
            updated_at=user.updated_at,
        )
        self._session.add(model)
        await self._session.commit()
        await self._session.refresh(model)
        return _to_record(model)

    async def update(self, user: UserRecord) -> UserRecord:
        model = await self._session.get(UserModel, user.id)
        if model is None:
            raise LookupError(f"User {user.id} does not exist")
        model.first_name = user.first_name
        model.last_name = user.last_name
        model.email = user.email.lower()
        model.password_hash = user.password_hash
        model.gender = user.gender
        model.birthday = user.birthday
        model.phone_number = user.phone_number
        model.address = user.address
        model.role = user.role
        model.status = user.status
        model.updated_at = user.updated_at
        await self._session.commit()
        await self._session.refresh(model)
        return _to_record(model)

    async def delete(self, user_id: UUID) -> UserRecord | None:
        model = await self._session.get(UserModel, user_id)
        if model is None:
            return None
        record = _to_record(model)
        await self._session.delete(model)
        await self._session.commit()
        return record
