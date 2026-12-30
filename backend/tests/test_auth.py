from datetime import UTC, datetime
from uuid import uuid4

import httpx
import pytest

from app.config import Settings
from app.domain.entities import UserRecord
from app.domain.exceptions import BadRequestError
from app.models.auth import RegisterReq
from app.models.enums import EventOtp, GenderUsers, RoleUsers, StatusUsers
from app.services.auth import AuthService
from app.utils.security import hash_password
from app.utils.uuid import generate_uuid7
from tests.fakes.otp import FakeOtpSender, FakeOtpStore
from tests.fakes.repositories import FakeTokenRepository, FakeUserRepository


def _register_payload(
    *,
    email: str = "siti@example.com",
    password: str = "secret123",
    verify_password: str = "secret123",
) -> dict[str, object]:
    return {
        "first_name": "Siti",
        "last_name": "Rahma",
        "email": email,
        "password": password,
        "verify_password": verify_password,
        "gender": "female",
        "birthday": "2000-01-01T00:00:00Z",
    }


async def test_auth_service_register_rejects_password_mismatch(
    test_settings: Settings,
    user_repo: FakeUserRepository,
    token_repo: FakeTokenRepository,
    otp_store: FakeOtpStore,
    otp_sender: FakeOtpSender,
) -> None:
    service = AuthService(
        settings=test_settings,
        user_repo=user_repo,
        token_repo=token_repo,
        otp_store=otp_store,
        otp_sender=otp_sender,
    )
    payload = RegisterReq(
        first_name="Siti",
        last_name="Rahma",
        email="siti@example.com",
        password="secret123",
        verify_password="different",
        gender=GenderUsers.FEMALE,
        birthday=datetime(2000, 1, 1, tzinfo=UTC),
    )

    with pytest.raises(BadRequestError) as exc_info:
        await service.register(payload)

    assert exc_info.value.message == "Password did't match!"


async def test_register_and_verify_flow(
    client: httpx.AsyncClient,
    otp_sender: FakeOtpSender,
) -> None:
    register_res = await client.post("/api/auth/register", json=_register_payload())
    assert register_res.status_code == 202
    reg_body = register_res.json()
    assert reg_body["success"] is True
    assert reg_body["code"] == "OTP_SEND"
    assert reg_body["path"] == "/api/auth/register"
    registration_id = reg_body["data"]["registration_id"]

    sent_otp = otp_sender.last_otp_for("siti@example.com")
    assert sent_otp is not None

    # Non-consuming OTP verification succeeds and preserves OTP
    check_res = await client.post(
        "/api/auth/otp/verify",
        json={
            "email": "siti@example.com",
            "otp": sent_otp,
            "event": EventOtp.REGISTRATION_NEW_USER.value,
            "registration_id": registration_id,
        },
    )
    assert check_res.status_code == 200
    assert check_res.json()["data"] == {"is_valid": True}

    # Wrong OTP fails
    bad_verify = await client.post(
        "/api/auth/register/verify",
        json={
            "registration_id": registration_id,
            "otp": "000000" if sent_otp != "000000" else "111111",
        },
    )
    assert bad_verify.status_code == 400
    assert bad_verify.json()["code"] == "INVALID_OTP"

    # Correct OTP activates user and returns tokens
    verify_res = await client.post(
        "/api/auth/register/verify",
        json={"registration_id": registration_id, "otp": sent_otp},
    )
    assert verify_res.status_code == 200
    verify_body = verify_res.json()
    assert verify_body["success"] is True
    assert verify_body["data"]["access_token"]
    assert verify_body["data"]["refresh_token"]
    assert verify_body["data"]["user"]["status"] == "active"

    # Re-verifying an already active user returns 403
    again_res = await client.post(
        "/api/auth/register/verify",
        json={"registration_id": registration_id, "otp": sent_otp},
    )
    assert again_res.status_code == 403
    assert again_res.json()["code"] == "PERMISSION_DENIED"


async def test_register_duplicate_email_and_validation_error(
    client: httpx.AsyncClient,
    active_user: UserRecord,
) -> None:
    dup_res = await client.post(
        "/api/auth/register",
        json=_register_payload(email=active_user.email),
    )
    assert dup_res.status_code == 400
    assert dup_res.json()["code"] == "EMAIL_ALREADY_EXISTS"

    invalid_res = await client.post("/api/auth/register", json={"first_name": "Only"})
    assert invalid_res.status_code == 422
    invalid_body = invalid_res.json()
    assert invalid_body["success"] is False
    assert invalid_body["code"] == "VALIDATION_ERROR"
    assert invalid_body["errors"] is not None


async def test_login_active_inactive_banned_and_invalid(
    client: httpx.AsyncClient,
    user_repo: FakeUserRepository,
    active_user: UserRecord,
) -> None:
    # Active login
    ok_res = await client.post(
        "/api/auth/login",
        json={"identifier": active_user.email, "password": "secret123"},
    )
    assert ok_res.status_code == 200
    assert ok_res.json()["data"]["access_token"]
    assert ok_res.json()["data"]["refresh_token"]

    # Wrong password
    wrong_res = await client.post(
        "/api/auth/login",
        json={"identifier": active_user.email, "password": "wrong"},
    )
    assert wrong_res.status_code == 401
    assert wrong_res.json()["code"] == "AUTH_INVALID_CREDENTIALS"

    # Inactive login -> 202 with registration_id
    now = datetime.now(UTC)
    inactive = await user_repo.create(
        UserRecord(
            id=generate_uuid7(),
            first_name="Pending",
            last_name="User",
            email="pending@example.com",
            password_hash=hash_password("secret123"),
            gender=GenderUsers.MALE,
            birthday=datetime(2000, 1, 1, tzinfo=UTC),
            phone_number="",
            address="",
            role=RoleUsers.USER,
            status=StatusUsers.INACTIVE,
            created_at=now,
            updated_at=now,
        )
    )
    inactive_res = await client.post(
        "/api/auth/login",
        json={"identifier": inactive.email, "password": "secret123"},
    )
    assert inactive_res.status_code == 202
    assert inactive_res.json()["data"]["access_token"] is None
    assert inactive_res.json()["data"]["user"]["registration_id"] == str(inactive.id)

    # Banned login -> 401
    banned = await user_repo.create(
        UserRecord(
            id=generate_uuid7(),
            first_name="Banned",
            last_name="User",
            email="banned@example.com",
            password_hash=hash_password("secret123"),
            gender=GenderUsers.MALE,
            birthday=datetime(2000, 1, 1, tzinfo=UTC),
            phone_number="",
            address="",
            role=RoleUsers.USER,
            status=StatusUsers.BANNED,
            created_at=now,
            updated_at=now,
        )
    )
    banned_res = await client.post(
        "/api/auth/login",
        json={"identifier": banned.email, "password": "secret123"},
    )
    assert banned_res.status_code == 401
    assert banned_res.json()["message"] == "This account has banned!"


async def test_refresh_rotation_and_logout(
    client: httpx.AsyncClient,
    active_user: UserRecord,
) -> None:
    login_res = await client.post(
        "/api/auth/login",
        json={"identifier": active_user.email, "password": "secret123"},
    )
    tokens = login_res.json()["data"]
    old_refresh = tokens["refresh_token"]

    # Refresh rotates token
    refresh_res = await client.post("/api/auth/refresh", json={"refresh_token": old_refresh})
    assert refresh_res.status_code == 200
    new_tokens = refresh_res.json()["data"]
    new_access = new_tokens["access_token"]
    new_refresh = new_tokens["refresh_token"]
    assert new_refresh != old_refresh

    # Old refresh token is now revoked
    reuse_res = await client.post("/api/auth/refresh", json={"refresh_token": old_refresh})
    assert reuse_res.status_code == 401
    assert reuse_res.json()["message"] == "Refresh token has been revoked"

    # Logout revokes the active refresh token
    logout_res = await client.post(
        "/api/auth/logout",
        json={"refresh_token": new_refresh},
        headers={"Authorization": f"Bearer {new_access}"},
    )
    assert logout_res.status_code == 200
    assert logout_res.json()["message"] == "Logout successfully!"

    # Refresh after logout fails
    after_logout = await client.post("/api/auth/refresh", json={"refresh_token": new_refresh})
    assert after_logout.status_code == 401


async def test_otp_request_rate_limit_and_reset_password(
    client: httpx.AsyncClient,
    active_user: UserRecord,
    otp_sender: FakeOtpSender,
) -> None:
    # Request OTP up to limit (3 attempts in test_settings)
    for _ in range(3):
        res = await client.post(
            "/api/auth/otp",
            json={"event": EventOtp.RESET_PASSWORD.value, "email": active_user.email},
        )
        assert res.status_code == 200

    # 4th attempt is rate-limited
    limited = await client.post(
        "/api/auth/otp",
        json={"event": EventOtp.RESET_PASSWORD.value, "email": active_user.email},
    )
    assert limited.status_code == 400
    assert limited.json()["code"] == "TO_MANY_ATTEMPTS"

    otp = otp_sender.last_otp_for(active_user.email)
    assert otp is not None

    # Password mismatch on reset returns 401 per OpenAPI
    mismatch = await client.post(
        "/api/auth/reset-password/verify",
        json={
            "email": active_user.email,
            "otp": otp,
            "new_password": "newpassword123",
            "verify_password": "otherpassword",
        },
    )
    assert mismatch.status_code == 401

    # Valid reset updates password and issues fresh tokens
    reset_res = await client.post(
        "/api/auth/reset-password/verify",
        json={
            "email": active_user.email,
            "otp": otp,
            "new_password": "newpassword123",
            "verify_password": "newpassword123",
        },
    )
    assert reset_res.status_code == 200
    assert reset_res.json()["data"]["access_token"]

    # Login with new password succeeds
    login_res = await client.post(
        "/api/auth/login",
        json={"identifier": active_user.email, "password": "newpassword123"},
    )
    assert login_res.status_code == 200


async def test_otp_verify_requires_registration_id_for_registration_event(
    client: httpx.AsyncClient,
) -> None:
    res = await client.post(
        "/api/auth/otp/verify",
        json={
            "email": "nobody@example.com",
            "otp": "123456",
            "event": EventOtp.REGISTRATION_NEW_USER.value,
        },
    )
    assert res.status_code == 400
    assert res.json()["code"] == "VALIDATION_ERROR"


async def test_register_verify_unknown_user_returns_404(client: httpx.AsyncClient) -> None:
    res = await client.post(
        "/api/auth/register/verify",
        json={"registration_id": str(uuid4()), "otp": "123456"},
    )
    assert res.status_code == 404
    assert res.json()["code"] == "NOT_FOUND"
