from datetime import timedelta
from types import SimpleNamespace
from typing import Any
from uuid import uuid4

import httpx
import pytest

from app.domain.entities import UserRecord
from app.models.enums import AndroidPriority
from app.models.notification import AndroidConfig, AndroidNotificationConfig
from app.services.fcm_push import GoogleFcmPushService, parse_fcm_ttl
from tests.fakes.notification import FakeFcmPushService


def _fcm_message_payload(
    *,
    notif_type: str = "promo",
    topic: str | None = None,
    token: str | None = None,
) -> dict[str, object]:
    payload: dict[str, object] = {
        "type": notif_type,
        "notification": {
            "type": notif_type,
            "title": "Promo Spesial",
            "body": "Diskon pupuk 20% hari ini!",
            "image_url": "https://example.com/promo.png",
        },
        "data": {"screen": "promo-detail"},
        "android": {
            "priority": "high",
            "ttl": "3600s",
            "notification": {
                "channel_id": "agro_alerts",
                "sound": "default",
                "tag": "promo",
            },
        },
    }
    if topic is not None:
        payload["topic"] = topic
    if token is not None:
        payload["token"] = token
    return payload


def test_parse_fcm_ttl() -> None:
    assert parse_fcm_ttl("3600s") == timedelta(seconds=3600)
    assert parse_fcm_ttl("60") == timedelta(seconds=60)
    assert parse_fcm_ttl(None) is None
    assert parse_fcm_ttl("invalid") is None


async def test_google_fcm_push_service_calls_firebase_sdk(
    monkeypatch: pytest.MonkeyPatch,
) -> None:
    captured_multicast: list[Any] = []
    captured_topic: list[Any] = []

    def fake_send_multicast(message: Any, *, app: Any = None) -> Any:
        captured_multicast.append((message, app))
        return SimpleNamespace(success_count=len(message.tokens), failure_count=0)

    def fake_send(message: Any, *, app: Any = None) -> str:
        captured_topic.append((message, app))
        return "projects/demo/messages/123"

    monkeypatch.setattr("firebase_admin.messaging.send_each_for_multicast", fake_send_multicast)
    monkeypatch.setattr("firebase_admin.messaging.send", fake_send)

    fake_app: Any = object()
    service = GoogleFcmPushService(firebase_app=fake_app)

    android = AndroidConfig(
        priority=AndroidPriority.HIGH,
        ttl="3600s",
        notification=AndroidNotificationConfig(channel_id="alerts", sound="default", tag="t1"),
    )

    sent_count = await service.send_to_tokens(
        tokens=["tok-1", "tok-2"],
        title="Suhu Tinggi",
        body="Zona A melewati 35C",
        data={"type": "alert"},
        android=android,
    )
    assert sent_count == 2
    assert len(captured_multicast) == 1
    msg, used_app = captured_multicast[0]
    assert used_app is fake_app
    assert msg.tokens == ["tok-1", "tok-2"]
    assert msg.data == {"type": "alert"}
    assert msg.android.priority == "high"
    assert msg.android.ttl == timedelta(seconds=3600)

    msg_id = await service.send_to_topic(
        topic="all-users",
        title="Pengumuman",
        body="Maintenance malam ini",
        data={"type": "announcement"},
    )
    assert msg_id == "projects/demo/messages/123"
    assert captured_topic[0][0].topic == "all-users"


async def test_create_user_notification_and_owner_lifecycle(
    client: httpx.AsyncClient,
    active_user: UserRecord,
    admin_user: UserRecord,
    user_auth_headers: dict[str, str],
    admin_auth_headers: dict[str, str],
    fcm_push: FakeFcmPushService,
) -> None:
    _ = admin_user
    # Register a device for active_user first
    dev_res = await client.post(
        "/api/user/devices",
        json={"name": "Pixel 8", "fcm_token": "fcm-tok-budi-1", "platform": "Android"},
        headers=user_auth_headers,
    )
    assert dev_res.status_code == 201

    # Non-admin cannot create notification for a user
    forbidden = await client.post(
        f"/api/user/{active_user.id}/notification",
        json=_fcm_message_payload(),
        headers=user_auth_headers,
    )
    assert forbidden.status_code == 403

    # Admin creates notification for active_user -> persisted & pushed to registered device
    create_res = await client.post(
        f"/api/user/{active_user.id}/notification",
        json=_fcm_message_payload(),
        headers=admin_auth_headers,
    )
    assert create_res.status_code == 201
    created = create_res.json()["data"]
    notif_id = created["id"]
    assert created["is_read"] is False
    assert created["data"] == {"screen": "promo-detail", "type": "promo"}
    assert len(fcm_push.token_pushes) == 1
    assert fcm_push.token_pushes[0]["tokens"] == ["fcm-tok-budi-1"]

    # Owner lists notifications
    list_res = await client.get("/api/user/notifications", headers=user_auth_headers)
    assert list_res.status_code == 200
    assert len(list_res.json()["data"]) == 1
    assert list_res.json()["data"][0]["id"] == notif_id

    # Another user (admin) cannot view or delete active_user's notification
    other_get = await client.get(f"/api/user/notification/{notif_id}", headers=admin_auth_headers)
    assert other_get.status_code == 403
    other_del = await client.delete(
        f"/api/user/notification/{notif_id}",
        headers=admin_auth_headers,
    )
    assert other_del.status_code == 403

    # Owner views notification -> automatically marked as read
    get_res = await client.get(f"/api/user/notification/{notif_id}", headers=user_auth_headers)
    assert get_res.status_code == 200
    assert get_res.json()["data"]["is_read"] is True

    # Explicit mark-read endpoint works
    read_res = await client.patch(
        f"/api/user/notification/{notif_id}/read",
        headers=user_auth_headers,
    )
    assert read_res.status_code == 200
    assert read_res.json()["data"]["is_read"] is True

    # Owner deletes notification
    del_res = await client.delete(f"/api/user/notification/{notif_id}", headers=user_auth_headers)
    assert del_res.status_code == 200
    assert del_res.json()["data"]["id"] == notif_id

    # Missing notification returns 404
    missing = await client.get(f"/api/user/notification/{uuid4()}", headers=user_auth_headers)
    assert missing.status_code == 404


async def test_broadcast_topic_and_mark_all_read(
    client: httpx.AsyncClient,
    active_user: UserRecord,
    admin_user: UserRecord,
    user_auth_headers: dict[str, str],
    admin_auth_headers: dict[str, str],
    fcm_push: FakeFcmPushService,
) -> None:
    _ = active_user, admin_user
    # Missing topic returns 400
    bad_res = await client.post(
        "/api/user/notifications",
        json=_fcm_message_payload(topic=None),
        headers=admin_auth_headers,
    )
    assert bad_res.status_code == 400
    assert bad_res.json()["code"] == "VALIDATION_ERROR"

    # Valid topic broadcast sends to FCM topic and creates history for all users
    ok_res = await client.post(
        "/api/user/notifications",
        json=_fcm_message_payload(topic="greenhouse-updates"),
        headers=admin_auth_headers,
    )
    assert ok_res.status_code == 201
    assert ok_res.json()["message"] == "Notifikasi topic berhasil dikirim!"
    assert "'2' notifikasi dibuat" in ok_res.json()["data"]
    assert len(fcm_push.topic_pushes) == 1
    assert fcm_push.topic_pushes[0]["topic"] == "greenhouse-updates"

    # Mark all read for active_user
    read_all = await client.patch("/api/user/notifications/read-all", headers=user_auth_headers)
    assert read_all.status_code == 200

    list_res = await client.get("/api/user/notifications", headers=user_auth_headers)
    assert all(item["is_read"] is True for item in list_res.json()["data"])


async def test_system_notifications_on_login_and_admin_reset_password(
    client: httpx.AsyncClient,
    active_user: UserRecord,
    user_auth_headers: dict[str, str],
    admin_auth_headers: dict[str, str],
    fcm_push: FakeFcmPushService,
) -> None:
    await client.post(
        "/api/user/devices",
        json={"name": "Galaxy S24", "fcm_token": "tok-sys-1", "platform": "Android"},
        headers=user_auth_headers,
    )

    # Login triggers login_alert notification + FCM push
    login_res = await client.post(
        "/api/auth/login",
        json={"identifier": active_user.email, "password": "secret123"},
    )
    assert login_res.status_code == 200
    refresh_token = login_res.json()["data"]["refresh_token"]
    assert len(fcm_push.token_pushes) == 1

    # Refresh token must NOT trigger login_alert notification or FCM push
    refresh_res = await client.post(
        "/api/auth/refresh",
        json={"refresh_token": refresh_token},
    )
    assert refresh_res.status_code == 200
    assert len(fcm_push.token_pushes) == 1

    # Admin reset password triggers password_reset notification + FCM push
    reset_res = await client.post(
        f"/api/user/{active_user.id}/reset-password",
        headers=admin_auth_headers,
    )
    assert reset_res.status_code == 200

    notifs_res = await client.get("/api/user/notifications", headers=user_auth_headers)
    notifs = notifs_res.json()["data"]
    assert len(notifs) == 2
    notif_types = {item["type"] for item in notifs}
    assert notif_types == {"login_alert", "password_reset"}
    assert len(fcm_push.token_pushes) == 2
