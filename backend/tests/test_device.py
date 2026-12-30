from uuid import uuid4

import httpx

from app.domain.entities import UserRecord


async def test_device_crud_and_fcm_token_reassignment(
    client: httpx.AsyncClient,
    active_user: UserRecord,
    admin_user: UserRecord,
    user_auth_headers: dict[str, str],
    admin_auth_headers: dict[str, str],
) -> None:
    # Register device for active_user
    create_res = await client.post(
        "/api/user/devices",
        json={"name": "Pixel 8", "fcm_token": "shared-fcm-token-123", "platform": "Android"},
        headers=user_auth_headers,
    )
    assert create_res.status_code == 201
    device = create_res.json()["data"]
    device_id = device["id"]
    assert device["user_id"] == str(active_user.id)

    # List devices
    list_res = await client.get("/api/user/devices", headers=user_auth_headers)
    assert list_res.status_code == 200
    assert len(list_res.json()["data"]) == 1

    # Owner can view device; another user gets 403
    get_res = await client.get(f"/api/user/device/{device_id}", headers=user_auth_headers)
    assert get_res.status_code == 200
    forbidden_get = await client.get(f"/api/user/device/{device_id}", headers=admin_auth_headers)
    assert forbidden_get.status_code == 403

    # Re-registering same fcm_token under admin reassigns ownership & updates metadata
    reassign_res = await client.post(
        "/api/user/devices",
        json={"name": "Pixel 8 Pro", "fcm_token": "shared-fcm-token-123", "platform": "Android"},
        headers=admin_auth_headers,
    )
    assert reassign_res.status_code == 201
    reassigned = reassign_res.json()["data"]
    assert reassigned["id"] == device_id
    assert reassigned["user_id"] == str(admin_user.id)
    assert reassigned["name"] == "Pixel 8 Pro"

    # Original user no longer owns or can delete the device
    forbidden_del = await client.delete(
        f"/api/user/device/{device_id}",
        headers=user_auth_headers,
    )
    assert forbidden_del.status_code == 403

    # New owner (admin) deletes device
    del_res = await client.delete(f"/api/user/device/{device_id}", headers=admin_auth_headers)
    assert del_res.status_code == 200
    assert del_res.json()["data"]["id"] == device_id

    # Deleting unknown device returns 404
    missing = await client.delete(f"/api/user/device/{uuid4()}", headers=admin_auth_headers)
    assert missing.status_code == 404
