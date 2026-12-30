from datetime import datetime
from uuid import UUID

from pydantic import BaseModel, EmailStr, Field

from app.models.enums import GenderUsers, RoleUsers, StatusUsers


class User(BaseModel):
    """Compact user representation."""

    id: UUID
    first_name: str
    last_name: str
    email: EmailStr
    role: RoleUsers
    status: StatusUsers


class UserInactive(BaseModel):
    """Inactive user representation returned before registration OTP is verified."""

    registration_id: UUID
    first_name: str
    last_name: str
    email: EmailStr
    role: RoleUsers
    status: StatusUsers


class UserRes(BaseModel):
    """Detailed user profile representation."""

    id: UUID
    first_name: str
    last_name: str
    gender: GenderUsers | None = None
    birthday: datetime | None = None
    email: EmailStr
    phone_number: str = ""
    role: RoleUsers
    status: StatusUsers
    address: str = ""


class UpdateUserReq(BaseModel):
    """Partial update payload for the authenticated user's profile."""

    first_name: str | None = Field(default=None, min_length=1, max_length=100)
    last_name: str | None = Field(default=None, min_length=1, max_length=100)
    gender: GenderUsers | None = None
    birthday: datetime | None = None
    email: EmailStr | None = None
    phone_number: str | None = Field(default=None, max_length=30)
    address: str | None = None


class UserReq(BaseModel):
    """Admin payload for creating a new user."""

    first_name: str = Field(min_length=1, max_length=20)
    last_name: str = Field(min_length=1, max_length=50)
    email: EmailStr
    role: RoleUsers
    status: StatusUsers


class UserUpdate(BaseModel):
    """Admin payload for updating an existing user."""

    first_name: str | None = Field(default=None, min_length=1, max_length=100)
    last_name: str | None = Field(default=None, min_length=1, max_length=100)
    email: EmailStr | None = None
    role: RoleUsers | None = None
    status: StatusUsers | None = None
    birthday: datetime
    phone_number: str = Field(max_length=30)
    address: str
