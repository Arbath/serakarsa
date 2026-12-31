import asyncio
import json
from datetime import UTC, datetime

import httpx
import pytest
from fastapi import FastAPI
from fastapi.testclient import TestClient
from starlette.websockets import WebSocketDisconnect

from app.config import Settings
from app.domain.entities import UserRecord
from app.domain.iot_device import MqttMessageEvent
from app.models.enums import GenderUsers, RoleUsers, StatusUsers
from app.utils.security import create_access_token, hash_password
from app.utils.uuid import generate_uuid7
from app.workers.mqtt import MqttBroadcaster
from app.workers.mqtt_stream import sse_mqtt_event_stream
from tests.fakes.iot_device import FakeMqttPublisher
from tests.fakes.repositories import FakeUserRepository


async def _seed_other_user(
    user_repo: FakeUserRepository, settings: Settings
) -> tuple[UserRecord, dict[str, str]]:
    now = datetime.now(UTC)
    other = await user_repo.create(
        UserRecord(
            id=generate_uuid7(),
            first_name="Siti",
            last_name="Rahma",
            email="siti@example.com",
            password_hash=hash_password("secret123"),
            gender=GenderUsers.FEMALE,
            birthday=None,
            phone_number="08129999999",
            address="Bogor",
            role=RoleUsers.USER,
            status=StatusUsers.ACTIVE,
            created_at=now,
            updated_at=now,
        )
    )
    token = create_access_token(
        user_id=other.id,
        email=other.email,
        role=other.role,
        settings=settings,
    )
    return other, {"Authorization": f"Bearer {token}"}


# ------------------------------------------------------------------
# Device Features (Admin)
# ------------------------------------------------------------------


async def test_feature_crud_and_admin_guard(
    client: httpx.AsyncClient,
    admin_auth_headers: dict[str, str],
    user_auth_headers: dict[str, str],
) -> None:
    # Non-admin denied
    forbidden = await client.get("/api/iot/admin/device/feature", headers=user_auth_headers)
    assert forbidden.status_code == 403

    # Create
    created_res = await client.post(
        "/api/iot/admin/device/feature",
        headers=admin_auth_headers,
        json={"name": "irrigation", "description": "Automatic pump control"},
    )
    assert created_res.status_code == 201
    feature_id = created_res.json()["data"]["id"]
    assert created_res.json()["data"]["name"] == "irrigation"

    # Duplicate name rejected
    dup_res = await client.post(
        "/api/iot/admin/device/feature",
        headers=admin_auth_headers,
        json={"name": "irrigation", "description": "Duplicate"},
    )
    assert dup_res.status_code == 400

    # List & Detail
    list_res = await client.get("/api/iot/admin/device/feature", headers=admin_auth_headers)
    assert list_res.status_code == 200
    assert len(list_res.json()["data"]) == 1

    one_res = await client.get(
        f"/api/iot/admin/device/feature/{feature_id}",
        headers=admin_auth_headers,
    )
    assert one_res.status_code == 200
    assert one_res.json()["data"]["description"] == "Automatic pump control"

    # Patch
    patch_res = await client.patch(
        f"/api/iot/admin/device/feature/{feature_id}",
        headers=admin_auth_headers,
        json={"description": "Smart drip irrigation"},
    )
    assert patch_res.status_code == 200
    assert patch_res.json()["data"]["description"] == "Smart drip irrigation"

    # Delete -> 204
    del_res = await client.delete(
        f"/api/iot/admin/device/feature/{feature_id}",
        headers=admin_auth_headers,
    )
    assert del_res.status_code == 204

    not_found = await client.get(
        f"/api/iot/admin/device/feature/{feature_id}",
        headers=admin_auth_headers,
    )
    assert not_found.status_code == 404


# ------------------------------------------------------------------
# IoT Devices (Admin & User)
# ------------------------------------------------------------------


async def test_iot_device_lifecycle_and_role_restrictions(
    client: httpx.AsyncClient,
    active_user: UserRecord,
    user_repo: FakeUserRepository,
    test_settings: Settings,
    admin_auth_headers: dict[str, str],
    user_auth_headers: dict[str, str],
) -> None:
    _, other_headers = await _seed_other_user(user_repo, test_settings)

    f1 = (
        await client.post(
            "/api/iot/admin/device/feature",
            headers=admin_auth_headers,
            json={"name": "telemetry", "description": "Sensor readings"},
        )
    ).json()["data"]["id"]
    f2 = (
        await client.post(
            "/api/iot/admin/device/feature",
            headers=admin_auth_headers,
            json={"name": "relay", "description": "Relay control"},
        )
    ).json()["data"]["id"]

    # Admin creates IoT device bound to active_user with features
    create_res = await client.post(
        "/api/iot/admin/device",
        headers=admin_auth_headers,
        json={
            "name": "GH Node 1",
            "serial": "SN-001",
            "model": "ESP32-S3",
            "user_id": str(active_user.id),
            "feature": [f1],
        },
    )
    assert create_res.status_code == 201
    device = create_res.json()["data"]
    device_id = device["id"]
    assert device["feature"] == ["telemetry"]

    # Admin lists all devices
    admin_list = await client.get("/api/iot/admin/device", headers=admin_auth_headers)
    assert admin_list.status_code == 200
    assert len(admin_list.json()["data"]) == 1

    # Owner lists & gets detail
    user_list = await client.get("/api/iot/device", headers=user_auth_headers)
    assert user_list.status_code == 200
    assert len(user_list.json()["data"]) == 1

    other_get = await client.get(f"/api/iot/device/{device_id}", headers=other_headers)
    assert other_get.status_code == 404

    # Standard user PATCH only updates name (serial/model/feature ignored)
    user_patch = await client.patch(
        f"/api/iot/device/{device_id}",
        headers=user_auth_headers,
        json={"name": "GH Renamed", "serial": "HACKED", "model": "FAKE", "feature": [f2]},
    )
    assert user_patch.status_code == 200
    patched_data = user_patch.json()["data"]
    assert patched_data["name"] == "GH Renamed"
    assert patched_data["serial"] == "SN-001"
    assert patched_data["model"] == "ESP32-S3"
    assert patched_data["feature"] == ["telemetry"]

    # Admin PATCH can update serial and sync features
    admin_patch = await client.patch(
        f"/api/iot/device/{device_id}",
        headers=admin_auth_headers,
        json={"serial": "SN-001-REV2", "feature": [f1, f2]},
    )
    assert admin_patch.status_code == 200
    assert admin_patch.json()["data"]["serial"] == "SN-001-REV2"
    assert admin_patch.json()["data"]["feature"] == ["telemetry", "relay"]

    # Owner DELETE unbinds user_id -> None
    unbind_res = await client.delete(f"/api/iot/device/{device_id}", headers=user_auth_headers)
    assert unbind_res.status_code == 200
    assert unbind_res.json()["data"]["user_id"] is None

    # Owner can no longer see unbound device
    after_unbind = await client.get(f"/api/iot/device/{device_id}", headers=user_auth_headers)
    assert after_unbind.status_code == 404

    # Admin can permanently delete
    admin_del = await client.delete(
        f"/api/iot/admin/device/{device_id}",
        headers=admin_auth_headers,
    )
    assert admin_del.status_code == 204


# ------------------------------------------------------------------
# Sensors, Relays, Commands & Schedulers
# ------------------------------------------------------------------


async def test_sensor_relay_command_and_scheduler_endpoints(
    client: httpx.AsyncClient,
    active_user: UserRecord,
    admin_auth_headers: dict[str, str],
    user_auth_headers: dict[str, str],
    mqtt_publisher: FakeMqttPublisher,
) -> None:
    device_id = (
        await client.post(
            "/api/iot/admin/device",
            headers=admin_auth_headers,
            json={
                "name": "GH Node 2",
                "serial": "SN-002",
                "model": "ESP32",
                "user_id": str(active_user.id),
            },
        )
    ).json()["data"]["id"]

    # --- Sensors ---
    sensor_res = await client.post(
        f"/api/iot/admin/device/{device_id}/sensor",
        headers=admin_auth_headers,
        json={"name": "Temp Sensor", "model": "DHT22", "data": {"temp": 26.5}},
    )
    assert sensor_res.status_code == 200
    sensor_id = sensor_res.json()["data"]["id"]

    assert (
        await client.get(f"/api/iot/admin/device/{device_id}/sensor", headers=admin_auth_headers)
    ).status_code == 200
    assert (
        await client.get(f"/api/iot/device/{device_id}/sensor", headers=user_auth_headers)
    ).status_code == 200

    # User updates sensor: only name changes
    user_sensor_patch = await client.patch(
        f"/api/iot/device/{device_id}/sensor/{sensor_id}",
        headers=user_auth_headers,
        json={"name": "Air Temp", "model": "HACKED", "data": {"temp": 999}},
    )
    assert user_sensor_patch.status_code == 200
    assert user_sensor_patch.json()["data"]["name"] == "Air Temp"
    assert user_sensor_patch.json()["data"]["model"] == "DHT22"
    assert user_sensor_patch.json()["data"]["data"] == {"temp": 26.5}

    # --- Relays & Command ---
    relay_res = await client.post(
        f"/api/iot/admin/device/{device_id}/relay",
        headers=admin_auth_headers,
        json={"relay": "R1", "name": "Pump", "description": "Main pump", "status": "OFF"},
    )
    assert relay_res.status_code == 201
    relay_id = relay_res.json()["data"]["id"]

    relays_list = await client.get(f"/api/iot/device/{device_id}/relay", headers=user_auth_headers)
    assert relays_list.status_code == 200
    assert len(relays_list.json()["data"]) == 1

    relay_one = await client.get(
        f"/api/iot/device/{device_id}/relay/{relay_id}",
        headers=user_auth_headers,
    )
    assert relay_one.status_code == 200
    assert relay_one.json()["data"]["relay"] == "R1"

    # User patch relay: only name & description change
    relay_patch = await client.patch(
        f"/api/iot/device/{device_id}/relay/{relay_id}",
        headers=user_auth_headers,
        json={"name": "Water Pump", "description": "Zone A", "relay": "R9", "status": "ON"},
    )
    assert relay_patch.status_code == 200
    assert relay_patch.json()["data"]["name"] == "Water Pump"
    assert relay_patch.json()["data"]["description"] == "Zone A"
    assert relay_patch.json()["data"]["relay"] == "R1"
    assert relay_patch.json()["data"]["status"] == "OFF"

    # Live MQTT relay command
    cmd_res = await client.post(
        f"/api/iot/device/{device_id}/relay/command",
        headers=user_auth_headers,
        json={"relay": ["R1", "R2"], "status": "ON", "duration": 10},
    )
    assert cmd_res.status_code == 200
    assert mqtt_publisher.published == [
        (f"device/{device_id}/relay/command", "R1=ON\nR1_D=10\nR2=ON\nR2_D=10\n")
    ]

    # MQTT failure translates to 400
    mqtt_publisher.should_fail = True
    failed_cmd = await client.post(
        f"/api/iot/device/{device_id}/relay/command",
        headers=user_auth_headers,
        json={"relay": ["R1"], "status": "OFF"},
    )
    assert failed_cmd.status_code == 400
    mqtt_publisher.should_fail = False

    # --- Relay Schedulers (DB-Synced) ---
    sched_res = await client.post(
        f"/api/iot/device/{device_id}/relay/schedule",
        headers=user_auth_headers,
        json={
            "name": "Morning Irrigation",
            "relay": ["R1"],
            "status": "ON",
            "time": "06:30:00",
            "duration": 30,
            "repeat": ["Monday", "Wednesday"],
            "is_enable": True,
        },
    )
    assert sched_res.status_code == 200
    sched_data = sched_res.json()["data"]
    scheduler_id = sched_data["id"]
    assert sched_data["next_run_at"] is not None
    assert sched_data["repeat"] == ["Monday", "Wednesday"]

    sched_list = await client.get(
        f"/api/iot/device/{device_id}/relay/schedule",
        headers=user_auth_headers,
    )
    assert sched_list.status_code == 200
    assert len(sched_list.json()["data"]) == 1

    sched_one = await client.get(
        f"/api/iot/device/{device_id}/relay/schedule/{scheduler_id}",
        headers=user_auth_headers,
    )
    assert sched_one.status_code == 200

    # Disable schedule clears next_run_at
    sched_patch = await client.patch(
        f"/api/iot/device/{device_id}/relay/schedule/{scheduler_id}",
        headers=user_auth_headers,
        json={"is_enable": False},
    )
    assert sched_patch.status_code == 200
    assert sched_patch.json()["data"]["is_enable"] is False
    assert sched_patch.json()["data"]["next_run_at"] is None

    # Delete schedule -> 204
    sched_del = await client.delete(
        f"/api/iot/device/{device_id}/relay/schedule/{scheduler_id}",
        headers=user_auth_headers,
    )
    assert sched_del.status_code == 204

    # Delete relay -> 200 & delete sensor -> 204
    assert (
        await client.delete(f"/api/iot/admin/device/relay/{relay_id}", headers=admin_auth_headers)
    ).status_code == 200
    assert (
        await client.delete(
            f"/api/iot/admin/device/sensor/{sensor_id}",
            headers=admin_auth_headers,
        )
    ).status_code == 204


# ------------------------------------------------------------------
# Streaming: SSE & WebSocket (Header + Query Token Fallback)
# ------------------------------------------------------------------


async def test_sse_stream_auth_and_event_formatting(
    client: httpx.AsyncClient,
    active_user: UserRecord,
    admin_auth_headers: dict[str, str],
    test_settings: Settings,
    mqtt_broadcaster: MqttBroadcaster,
) -> None:
    device_id = (
        await client.post(
            "/api/iot/admin/device",
            headers=admin_auth_headers,
            json={
                "name": "Stream Node",
                "serial": "SN-STREAM",
                "model": "ESP32",
                "user_id": str(active_user.id),
            },
        )
    ).json()["data"]["id"]
    sensor_id = (
        await client.post(
            f"/api/iot/admin/device/{device_id}/sensor",
            headers=admin_auth_headers,
            json={"name": "Soil", "model": "Capacitive"},
        )
    ).json()["data"]["id"]

    # Unauthorized without header or query token
    unauth = await client.get(f"/api/iot/stream/device/{device_id}/sensor/{sensor_id}")
    assert unauth.status_code == 401

    # Query token fallback passes auth (missing sensor returns 404, proving auth succeeded)
    user_token = create_access_token(
        user_id=active_user.id,
        email=active_user.email,
        role=active_user.role,
        settings=test_settings,
    )
    not_found = await client.get(
        f"/api/iot/stream/device/{device_id}/sensor/{generate_uuid7()}",
        params={"token": user_token},
    )
    assert not_found.status_code == 404

    # Verify SSE generator directly: filters topic, wraps JSON and raw payloads, emits keep-alive
    target_topic = f"device/{device_id}/sensor/{sensor_id}/telemetry"
    stream = sse_mqtt_event_stream(mqtt_broadcaster, target_topic, keepalive_seconds=0.05)

    keepalive_chunk = await anext(stream)
    assert keepalive_chunk == ": keep-alive-ping\n\n"

    # Publish unrelated topic then matching JSON & raw payloads
    mqtt_broadcaster.broadcast(MqttMessageEvent(topic="other/topic", payload="ignore"))
    mqtt_broadcaster.broadcast(MqttMessageEvent(topic=target_topic, payload='{"moisture": 42}'))
    mqtt_broadcaster.broadcast(MqttMessageEvent(topic=target_topic, payload="plain-text"))

    first_event = await anext(stream)
    assert first_event.startswith("data: ")
    parsed_first = json.loads(first_event.removeprefix("data: ").strip())
    assert parsed_first == {"topic": target_topic, "data": {"moisture": 42}}

    second_event = await anext(stream)
    parsed_second = json.loads(second_event.removeprefix("data: ").strip())
    assert parsed_second == {"topic": target_topic, "data": {"raw": "plain-text"}}

    await stream.aclose()


def test_websocket_stream_bidirectional_header_and_query_token(
    app: FastAPI,
    active_user: UserRecord,
    admin_auth_headers: dict[str, str],
    test_settings: Settings,
    mqtt_broadcaster: MqttBroadcaster,
    mqtt_publisher: FakeMqttPublisher,
) -> None:
    user_token = create_access_token(
        user_id=active_user.id,
        email=active_user.email,
        role=active_user.role,
        settings=test_settings,
    )

    with TestClient(app) as sync_client:
        device_id = sync_client.post(
            "/api/iot/admin/device",
            headers=admin_auth_headers,
            json={
                "name": "WS Node",
                "serial": "SN-WS",
                "model": "ESP32",
                "user_id": str(active_user.id),
            },
        ).json()["data"]["id"]

        # Without token -> rejected with 1008
        with (
            pytest.raises(WebSocketDisconnect) as exc_info,
            sync_client.websocket_connect(f"/api/iot/stream/device/{device_id}"),
        ):
            pass
        assert exc_info.value.code == 1008

        # Connect using ?token=... query fallback and verify bidirectional forwarding
        with sync_client.websocket_connect(
            f"/api/iot/stream/device/{device_id}?token={user_token}"
        ) as ws:
            ws.send_text("R1=ON\n")
            mqtt_broadcaster.broadcast(
                MqttMessageEvent(
                    topic=f"device/{device_id}/telemetry",
                    payload='{"temp": 29.1}',
                )
            )
            received = ws.receive_text()
            assert received == '{"temp": 29.1}'

        assert (f"device/{device_id}/relay", "R1=ON\n") in mqtt_publisher.published

        # Connect using Authorization header
        with sync_client.websocket_connect(
            f"/api/iot/stream/device/{device_id}",
            headers={"Authorization": f"Bearer {user_token}"},
        ) as ws:
            mqtt_broadcaster.broadcast(
                MqttMessageEvent(
                    topic=f"device/{device_id}/telemetry",
                    payload="ok-header",
                )
            )
            assert ws.receive_text() == "ok-header"

    # Ensure broadcaster cleaned up all subscriber queues
    assert asyncio.run(_count_subscribers(mqtt_broadcaster)) == 0


async def _count_subscribers(broadcaster: MqttBroadcaster) -> int:
    return len(broadcaster._subscribers)
