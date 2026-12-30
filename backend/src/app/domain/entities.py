from dataclasses import dataclass
from datetime import datetime
from uuid import UUID

from app.models.enums import GenderUsers, RoleUsers, StatusUsers


@dataclass(slots=True)
class UserRecord:
    """Domain entity representing a stored user."""

    id: UUID
    first_name: str
    last_name: str
    email: str
    password_hash: str
    gender: GenderUsers | None
    birthday: datetime | None
    phone_number: str
    address: str
    role: RoleUsers
    status: StatusUsers
    created_at: datetime
    updated_at: datetime


@dataclass(slots=True)
class TokenRecord:
    """Domain entity representing a persisted refresh token."""

    id: UUID
    user_id: UUID
    token_hash: str
    expires_at: datetime
    revoked_at: datetime | None
    created_at: datetime
