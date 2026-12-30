from datetime import datetime
from uuid import UUID

from sqlalchemy import select, update
from sqlalchemy.ext.asyncio import AsyncSession

from app.domain.entities import TokenRecord
from app.models.db.token import TokenModel


def _to_record(model: TokenModel) -> TokenRecord:
    return TokenRecord(
        id=model.id,
        user_id=model.user_id,
        token_hash=model.token_hash,
        expires_at=model.expires_at,
        revoked_at=model.revoked_at,
        created_at=model.created_at,
    )


class SQLAlchemyTokenRepository:
    """Async SQLAlchemy implementation of TokenRepositoryProtocol."""

    def __init__(self, session: AsyncSession) -> None:
        self._session = session

    async def create(self, token: TokenRecord) -> TokenRecord:
        model = TokenModel(
            id=token.id,
            user_id=token.user_id,
            token_hash=token.token_hash,
            expires_at=token.expires_at,
            revoked_at=token.revoked_at,
            created_at=token.created_at,
        )
        self._session.add(model)
        await self._session.commit()
        await self._session.refresh(model)
        return _to_record(model)

    async def find_by_token_hash(self, token_hash: str) -> TokenRecord | None:
        stmt = select(TokenModel).where(TokenModel.token_hash == token_hash)
        result = await self._session.execute(stmt)
        model = result.scalar_one_or_none()
        return _to_record(model) if model is not None else None

    async def revoke(self, token_id: UUID, revoked_at: datetime) -> None:
        stmt = (
            update(TokenModel)
            .where(TokenModel.id == token_id, TokenModel.revoked_at.is_(None))
            .values(revoked_at=revoked_at)
        )
        await self._session.execute(stmt)
        await self._session.commit()

    async def revoke_all_for_user(self, user_id: UUID, revoked_at: datetime) -> None:
        stmt = (
            update(TokenModel)
            .where(TokenModel.user_id == user_id, TokenModel.revoked_at.is_(None))
            .values(revoked_at=revoked_at)
        )
        await self._session.execute(stmt)
        await self._session.commit()
