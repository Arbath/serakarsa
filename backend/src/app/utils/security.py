import asyncio
import hashlib
import secrets
from dataclasses import dataclass
from datetime import UTC, datetime, timedelta
from typing import Literal
from uuid import UUID

import jwt
from pwdlib import PasswordHash
from pwdlib.hashers.argon2 import Argon2Hasher

from app.config import Settings
from app.domain.exceptions import UnauthorizedError
from app.models.enums import ResponseCode, RoleUsers
from app.utils.uuid import generate_uuid7

_password_hasher = PasswordHash((Argon2Hasher(),))


@dataclass(slots=True, frozen=True)
class TokenClaims:
    """Validated JWT claims extracted from an access or refresh token."""

    user_id: UUID
    token_type: Literal["access", "refresh"]
    email: str | None
    role: RoleUsers | None
    expires_at: datetime


def hash_password(password: str) -> str:
    """Hash a plaintext password using Argon2."""
    return _password_hasher.hash(password)


def verify_password(password: str, password_hash: str) -> bool:
    """Verify a plaintext password against a stored Argon2 hash."""
    return _password_hasher.verify(password, password_hash)


async def hash_password_async(password: str) -> str:
    """Hash a password off the event loop."""
    return await asyncio.to_thread(hash_password, password)


async def verify_password_async(password: str, password_hash: str) -> bool:
    """Verify a password off the event loop."""
    return await asyncio.to_thread(verify_password, password, password_hash)


def hash_token(raw_token: str) -> str:
    """Return the SHA-256 hex digest of a raw token string."""
    return hashlib.sha256(raw_token.encode("utf-8")).hexdigest()


def generate_otp_code() -> str:
    """Generate a cryptographically secure 6-digit numeric OTP."""
    return f"{secrets.randbelow(1_000_000):06d}"


def _require_secret_key(settings: Settings) -> str:
    if not settings.secret_key:
        raise RuntimeError("SECRET_KEY must be configured for JWT operations")
    return settings.secret_key


def create_access_token(
    *,
    user_id: UUID,
    email: str,
    role: RoleUsers,
    settings: Settings,
) -> str:
    """Issue an HS256-signed JWT access token."""
    now = datetime.now(UTC)
    expires_at = now + timedelta(minutes=settings.access_token_expire_minutes)
    payload: dict[str, object] = {
        "sub": str(user_id),
        "email": email,
        "role": role.value,
        "type": "access",
        "iat": int(now.timestamp()),
        "exp": int(expires_at.timestamp()),
        "jti": str(generate_uuid7()),
    }
    return jwt.encode(payload, _require_secret_key(settings), algorithm=settings.algorithm)


def create_refresh_token(
    *,
    user_id: UUID,
    settings: Settings,
) -> tuple[str, datetime]:
    """Issue an HS256-signed JWT refresh token and return it with its expiration time."""
    now = datetime.now(UTC)
    expires_at = now + timedelta(days=settings.refresh_token_expire_days)
    payload: dict[str, object] = {
        "sub": str(user_id),
        "type": "refresh",
        "iat": int(now.timestamp()),
        "exp": int(expires_at.timestamp()),
        "jti": str(generate_uuid7()),
    }
    token = jwt.encode(payload, _require_secret_key(settings), algorithm=settings.algorithm)
    return token, expires_at


def decode_jwt_token(
    token: str,
    *,
    settings: Settings,
    expected_type: Literal["access", "refresh"],
) -> TokenClaims:
    """Decode and validate an HS256 JWT token."""
    try:
        decoded = jwt.decode(
            token,
            _require_secret_key(settings),
            algorithms=[settings.algorithm],
        )
    except jwt.ExpiredSignatureError as exc:
        raise UnauthorizedError(
            "Invalid or expired access token" if expected_type == "access" else "Token has expired",
            code=ResponseCode.AUTH_TOKEN_EXPIRED,
        ) from exc
    except jwt.InvalidTokenError as exc:
        raise UnauthorizedError(
            "Invalid token",
            code=ResponseCode.AUTH_INVALID_CREDENTIALS,
        ) from exc

    raw_type = decoded.get("type")
    if raw_type != expected_type:
        raise UnauthorizedError("Invalid token", code=ResponseCode.AUTH_INVALID_CREDENTIALS)

    raw_sub = decoded.get("sub")
    raw_exp = decoded.get("exp")
    if not isinstance(raw_sub, str) or not isinstance(raw_exp, int | float):
        raise UnauthorizedError("Invalid token", code=ResponseCode.AUTH_INVALID_CREDENTIALS)

    try:
        user_id = UUID(raw_sub)
    except ValueError as exc:
        raise UnauthorizedError(
            "Invalid token",
            code=ResponseCode.AUTH_INVALID_CREDENTIALS,
        ) from exc

    email: str | None = None
    role: RoleUsers | None = None
    if expected_type == "access":
        raw_email = decoded.get("email")
        raw_role = decoded.get("role")
        if not isinstance(raw_email, str) or not isinstance(raw_role, str):
            raise UnauthorizedError("Invalid token", code=ResponseCode.AUTH_INVALID_CREDENTIALS)
        try:
            role = RoleUsers(raw_role)
        except ValueError as exc:
            raise UnauthorizedError(
                "Invalid token",
                code=ResponseCode.AUTH_INVALID_CREDENTIALS,
            ) from exc
        email = raw_email

    return TokenClaims(
        user_id=user_id,
        token_type=expected_type,
        email=email,
        role=role,
        expires_at=datetime.fromtimestamp(raw_exp, tz=UTC),
    )
