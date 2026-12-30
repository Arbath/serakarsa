from uuid import uuid4

import httpx

from app.domain.entities import UserRecord
from app.models.enums import RoleUsers, StatusUsers
from app.models.user import UserReq
from app.services.user import UserService
from tests.fakes.repositories import FakeTokenRepository, FakeUserRepository


async def test_user_service_creates_user_directly(
    user_repo: FakeUserRepository,
    token_repo: FakeTokenRepository,
) -> None:
    service = UserService(user_repo=user_repo, token_repo=token_repo)

    created = await service.create_user(
        UserReq(
            first_name="Dewi",
            last_name="Lestari",
            email="dewi@example.com",
            role=RoleUsers.MODERATOR,
            status=StatusUsers.ACTIVE,
        )
    )

    assert created.email == "dewi@example.com"
    assert created.role == RoleUsers.MODERATOR
    assert created.status == StatusUsers.ACTIVE


async def test_get_and_update_me_without_credit_field(
    client: httpx.AsyncClient,
    active_user: UserRecord,
    user_auth_headers: dict[str, str],
) -> None:
    me_res = await client.get("/api/user/me", headers=user_auth_headers)
    assert me_res.status_code == 200
    profile = me_res.json()["data"]
    assert profile["id"] == str(active_user.id)
    assert profile["email"] == active_user.email
    assert "credit" not in profile

    patch_res = await client.patch(
        "/api/user/me",
        json={"first_name": "Budi Updated", "address": "Dramaga"},
        headers=user_auth_headers,
    )
    assert patch_res.status_code == 200
    updated = patch_res.json()["data"]
    assert updated["first_name"] == "Budi Updated"
    assert updated["last_name"] == "Santoso"
    assert updated["address"] == "Dramaga"
    assert "credit" not in updated


async def test_credit_endpoint_is_not_exposed(
    client: httpx.AsyncClient,
    user_auth_headers: dict[str, str],
) -> None:
    res = await client.get("/api/user/credit", headers=user_auth_headers)
    assert res.status_code in (400, 403, 404)
    # `/api/user/credit` matches `/api/user/{user_id}` with non-UUID or returns 404;
    # ensure it never serves a credit balance.
    assert "credit" not in (res.json().get("data") or {})


async def test_me_requires_bearer_token(client: httpx.AsyncClient) -> None:
    res = await client.get("/api/user/me")
    assert res.status_code == 401
    assert res.json()["code"] == "AUTH_INVALID_CREDENTIALS"


async def test_admin_user_crud_and_reset_password(
    client: httpx.AsyncClient,
    active_user: UserRecord,
    admin_auth_headers: dict[str, str],
    user_auth_headers: dict[str, str],
) -> None:
    # Non-admin receives 403
    forbidden = await client.get("/api/user", headers=user_auth_headers)
    assert forbidden.status_code == 403
    assert forbidden.json()["code"] == "PERMISSION_DENIED"

    # Admin lists users
    list_res = await client.get("/api/user", headers=admin_auth_headers)
    assert list_res.status_code == 200
    assert list_res.json()["message"] == "List semua users"
    assert len(list_res.json()["data"]) >= 2

    # Admin creates user (initial password == email)
    create_res = await client.post(
        "/api/user",
        json={
            "first_name": "Andi",
            "last_name": "Wijaya",
            "email": "andi@example.com",
            "role": "user",
            "status": "active",
        },
        headers=admin_auth_headers,
    )
    assert create_res.status_code == 201
    created_id = create_res.json()["data"]["id"]

    # Newly created user can log in with email as initial password
    login_res = await client.post(
        "/api/auth/login",
        json={"identifier": "andi@example.com", "password": "andi@example.com"},
    )
    assert login_res.status_code == 200

    # Admin gets user by ID
    get_res = await client.get(f"/api/user/{created_id}", headers=admin_auth_headers)
    assert get_res.status_code == 200
    assert get_res.json()["data"]["email"] == "andi@example.com"

    # Invalid UUID returns 400
    bad_uuid = await client.get("/api/user/not-a-uuid", headers=admin_auth_headers)
    assert bad_uuid.status_code == 400
    assert bad_uuid.json()["message"] == "URL Path Error: Invalid UUID"

    # Admin updates user
    update_res = await client.patch(
        f"/api/user/{created_id}",
        json={
            "first_name": "Andi Updated",
            "role": "moderator",
            "birthday": "1998-06-15T00:00:00Z",
            "phone_number": "08999999999",
            "address": "Jakarta",
        },
        headers=admin_auth_headers,
    )
    assert update_res.status_code == 200
    assert update_res.json()["data"]["first_name"] == "Andi Updated"
    assert update_res.json()["data"]["role"] == "moderator"

    # Admin resets user password back to email
    reset_res = await client.post(
        f"/api/user/{active_user.id}/reset-password",
        headers=admin_auth_headers,
    )
    assert reset_res.status_code == 200
    login_after_reset = await client.post(
        "/api/auth/login",
        json={"identifier": active_user.email, "password": active_user.email},
    )
    assert login_after_reset.status_code == 200

    # Admin deletes user
    delete_res = await client.delete(f"/api/user/{created_id}", headers=admin_auth_headers)
    assert delete_res.status_code == 200
    assert delete_res.json()["data"]["id"] == created_id

    # Deleting unknown user returns 404
    missing_res = await client.delete(f"/api/user/{uuid4()}", headers=admin_auth_headers)
    assert missing_res.status_code == 404
