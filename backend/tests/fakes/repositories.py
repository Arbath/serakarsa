from dataclasses import replace
from datetime import datetime
from uuid import UUID

from app.domain.entities import TokenRecord, UserRecord


class FakeUserRepository:
    """In-memory implementation of UserRepositoryProtocol for testing."""

    def __init__(self, initial_users: list[UserRecord] | None = None) -> None:
        self._users: dict[UUID, UserRecord] = {}
        for user in initial_users or []:
            self._users[user.id] = replace(user)

    async def find_by_id(self, user_id: UUID) -> UserRecord | None:
        user = self._users.get(user_id)
        return replace(user) if user is not None else None

    async def find_by_email(self, email: str) -> UserRecord | None:
        target = email.lower()
        for user in self._users.values():
            if user.email.lower() == target:
                return replace(user)
        return None

    async def list_all(self) -> list[UserRecord]:
        ordered = sorted(self._users.values(), key=lambda u: u.created_at, reverse=True)
        return [replace(user) for user in ordered]

    async def create(self, user: UserRecord) -> UserRecord:
        stored = replace(user, email=user.email.lower())
        self._users[stored.id] = stored
        return replace(stored)

    async def update(self, user: UserRecord) -> UserRecord:
        if user.id not in self._users:
            raise LookupError(f"User {user.id} does not exist")
        stored = replace(user, email=user.email.lower())
        self._users[stored.id] = stored
        return replace(stored)

    async def delete(self, user_id: UUID) -> UserRecord | None:
        removed = self._users.pop(user_id, None)
        return replace(removed) if removed is not None else None


class FakeTokenRepository:
    """In-memory implementation of TokenRepositoryProtocol for testing."""

    def __init__(self) -> None:
        self._tokens: dict[UUID, TokenRecord] = {}

    async def create(self, token: TokenRecord) -> TokenRecord:
        stored = replace(token)
        self._tokens[stored.id] = stored
        return replace(stored)

    async def find_by_token_hash(self, token_hash: str) -> TokenRecord | None:
        for token in self._tokens.values():
            if token.token_hash == token_hash:
                return replace(token)
        return None

    async def revoke(self, token_id: UUID, revoked_at: datetime) -> None:
        token = self._tokens.get(token_id)
        if token is not None and token.revoked_at is None:
            token.revoked_at = revoked_at

    async def revoke_all_for_user(self, user_id: UUID, revoked_at: datetime) -> None:
        for token in self._tokens.values():
            if token.user_id == user_id and token.revoked_at is None:
                token.revoked_at = revoked_at
