from datetime import datetime
from uuid import UUID

from pydantic import BaseModel, EmailStr, Field

from app.models.enums import EventOtp, GenderUsers, RoleUsers
from app.models.user import User, UserInactive


class RegisterReq(BaseModel):
    """Request payload for user self-registration."""

    first_name: str = Field(min_length=1, max_length=100)
    last_name: str = Field(min_length=1, max_length=100)
    email: EmailStr
    password: str = Field(min_length=6, max_length=128)
    verify_password: str = Field(min_length=1, max_length=128)
    gender: GenderUsers
    birthday: datetime


class RegisterRes(BaseModel):
    """Response payload returned when registration OTP is dispatched."""

    first_name: str
    last_name: str
    email: EmailStr
    gender: GenderUsers
    birthday: datetime
    registration_id: UUID


class RegisterVerify(BaseModel):
    """Request payload to verify registration OTP and activate account."""

    registration_id: UUID
    otp: str = Field(pattern=r"^[0-9]{6}$")


class LoginReq(BaseModel):
    """Request payload for email/password login."""

    identifier: EmailStr
    password: str = Field(min_length=1, max_length=128)


class LoginRes(BaseModel):
    """Authenticated session payload for an active user."""

    access_token: str | None = None
    refresh_token: str | None = None
    user: User


class LoginResInactive(BaseModel):
    """Response payload when an inactive user attempts to log in."""

    access_token: str | None = None
    refresh_token: str | None = None
    user: UserInactive


class RefreshTokenReq(BaseModel):
    """Request payload carrying a refresh token for logout or rotation."""

    refresh_token: str = Field(min_length=1)


class ResetPassword(BaseModel):
    """Request payload for resetting password using a verified OTP."""

    email: EmailStr
    otp: str = Field(pattern=r"^[0-9]{6}$")
    new_password: str = Field(min_length=6, max_length=128)
    verify_password: str = Field(min_length=1, max_length=128)


class OtpReq(BaseModel):
    """Request payload to trigger an OTP email."""

    event: EventOtp
    email: EmailStr


class OtpRes(BaseModel):
    """Response payload acknowledging an OTP dispatch."""

    event: EventOtp
    send_to: EmailStr


class VerifyOtpReq(BaseModel):
    """Request payload to verify an OTP without consuming it."""

    email: EmailStr
    otp: str = Field(pattern=r"^[0-9]{6}$")
    event: EventOtp
    registration_id: UUID | None = None


class VerifyOtpRes(BaseModel):
    """Result of a non-consuming OTP verification."""

    is_valid: bool


class AuthenticatedUser(BaseModel):
    """Identity extracted from a verified Bearer JWT."""

    user_id: UUID
    email: EmailStr
    role: RoleUsers
