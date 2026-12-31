from datetime import UTC, datetime
from zoneinfo import ZoneInfo

from app.domain.entities import UserRecord
from app.models.auth import AuthenticatedUser
from app.models.device import CreateDeviceUser
from app.models.enums import RoleUsers
from app.models.iot_device import DeviceRelayCreate, DeviceSensorCreate, IotDeviceCreate
from app.services.agent_prompts import build_sera_system_prompt
from app.services.agent_tools import (
    AgentServicesScopeFactory,
    NativeAgentActionExecutor,
    build_sera_tools,
    redact_approval_args,
)
from tests.fakes.agent import FakePendingApprovalStore
from tests.fakes.iot_device import (
    FakeDeviceRelayRepository,
    FakeDeviceSchedulerRepository,
    FakeDeviceSensorRepository,
    FakeIotDeviceRepository,
    FakeMqttPublisher,
)
from tests.fakes.notification import FakeDeviceRepository, FakeNotificationRepository
from tests.fakes.otp import FakeOtpSender


def _actor_from(user: UserRecord) -> AuthenticatedUser:
    return AuthenticatedUser(user_id=user.id, email=user.email, role=user.role)


def test_sera_system_prompt_identity_and_hitl_rules(active_user: UserRecord) -> None:
    actor = _actor_from(active_user)
    prompt = build_sera_system_prompt(
        datetime(2026, 12, 31, 9, 0, tzinfo=ZoneInfo("Asia/Jakarta")), actor
    )
    assert "Sera" in prompt
    assert "Serakarsa" in prompt
    assert "Human-in-the-Loop" in prompt
    assert "MENUNGGU_PERSETUJUAN_MANUSIA" in prompt
    assert "Tanpa Simbol Markdown" in prompt
    assert active_user.email in prompt


def test_redact_approval_args_masks_passwords_and_otp() -> None:
    redacted = redact_approval_args(
        {
            "email": "budi@example.com",
            "otp": "123456",
            "new_password": "supersecret",
            "verify_password": "supersecret",
        }
    )
    assert redacted == {
        "email": "budi@example.com",
        "otp": "***",
        "new_password": "***",
        "verify_password": "***",
    }


async def test_sera_native_tools_iot_profile_notifications_and_role_scoping(
    active_user: UserRecord,
    admin_user: UserRecord,
    agent_services_scope: AgentServicesScopeFactory,
    agent_approval_store: FakePendingApprovalStore,
    agent_executor: NativeAgentActionExecutor,
    iot_device_repo: FakeIotDeviceRepository,
    sensor_repo: FakeDeviceSensorRepository,
    relay_repo: FakeDeviceRelayRepository,
    scheduler_repo: FakeDeviceSchedulerRepository,
    notification_repo: FakeNotificationRepository,
    device_repo: FakeDeviceRepository,
    otp_sender: FakeOtpSender,
    mqtt_publisher: FakeMqttPublisher,
) -> None:
    user_actor = _actor_from(active_user)
    admin_actor = _actor_from(admin_user)
    tz = ZoneInfo("Asia/Jakarta")

    # Seed IoT device + sensor + relay + FCM device
    iot_dev = await iot_device_repo.create(
        IotDeviceCreate(
            name="GH Utama",
            serial="SN-NATIVE-1",
            model="ESP32-S3",
            user_id=active_user.id,
        )
    )
    await sensor_repo.create(
        iot_dev.id,
        DeviceSensorCreate(name="DHT22", model="DHT22", data={"temperature": 28.5, "humidity": 72}),
    )
    await relay_repo.create(
        iot_dev.id,
        DeviceRelayCreate(relay="R1", name="Pompa Air", status="OFF"),
    )
    async with agent_services_scope() as svc:
        fcm_dev = await svc.device_service.register_device(
            active_user.id,
            CreateDeviceUser(name="Pixel 9", fcm_token="fcm-tok-1", platform="Android"),
        )

    user_tools = {
        t.name: t
        for t in build_sera_tools(
            actor=user_actor,
            message_id="msg-turn-1",
            services_scope=agent_services_scope,
            approvals=agent_approval_store,
            executor=agent_executor,
            tz=tz,
            approval_ttl_seconds=300,
        )
    }

    # Standard user does NOT receive admin tools & does NOT have irrigation-locked tool names
    assert "tool_control_relay" in user_tools
    assert "tool_schedule_relay" in user_tools
    assert "tool_control_irrigation" not in user_tools
    assert "tool_admin_list_users" not in user_tools
    assert "tool_broadcast_notification" not in user_tools

    # Read-only tools work natively without HTTP
    assert "GH Utama" in await user_tools["tool_get_my_devices"].ainvoke({})
    assert "28.5 °C" in await user_tools["tool_get_sensors"].ainvoke({"device_id": str(iot_dev.id)})
    assert "Pompa Air" in await user_tools["tool_get_relay_status"].ainvoke(
        {"device_id": str(iot_dev.id)}
    )
    assert active_user.email in await user_tools["tool_get_my_profile"].ainvoke({})
    assert "Pixel 9" in await user_tools["tool_list_fcm_devices"].ainvoke({})

    # Propose schedule in WIB (07:00 WIB -> 00:00 UTC) and verify anti-self-approve guard
    propose_res = await user_tools["tool_schedule_relay"].ainvoke(
        {
            "device_id": str(iot_dev.id),
            "name": "Jadwal Pagi",
            "action": "ON",
            "relays": ["R1"],
            "time": "07:00",
            "repeat": ["Monday"],
            "duration": 120,
        }
    )
    assert "MENUNGGU_PERSETUJUAN_MANUSIA" in propose_res
    pending = await agent_approval_store.list_for_user(str(active_user.id))
    assert len(pending) == 1
    aid = pending[0].approval_id

    # Same-turn self-approval is strictly blocked by code!
    blocked = await user_tools["tool_confirm_pending_action"].ainvoke({"approval_id": aid})
    assert "DITOLAK_HITL" in blocked

    # Execute after explicit approval -> stored in UTC 00:00:00
    exec_res = await agent_executor.execute(user_actor, pending[0].tool_name, pending[0].args)
    assert "SUKSES BUAT JADWAL RELAY!" in exec_res
    scheds = await scheduler_repo.find_by_device(iot_dev.id)
    assert len(scheds) == 1
    assert scheds[0].time.strftime("%H:%M:%S") == "00:00:00"
    # Reading back converts UTC 00:00 -> 07:00 WIB
    sched_text = await user_tools["tool_get_schedules"].ainvoke({"device_id": str(iot_dev.id)})
    assert "07:00:00" in sched_text

    # Profile update via executor
    prof_res = await agent_executor.execute(
        user_actor,
        "tool_update_my_profile",
        {"first_name": "Budi Updated", "address": "Dramaga IPB"},
    )
    assert "SUKSES UPDATE PROFIL!" in prof_res
    assert "Budi Updated" in await user_tools["tool_get_my_profile"].ainvoke({})

    # Request reset password OTP + send self notification + delete FCM device
    otp_res = await agent_executor.execute(user_actor, "tool_request_reset_password_otp", {})
    assert "SUKSES KIRIM OTP" in otp_res
    assert len(otp_sender.sent) == 1

    notif_res = await agent_executor.execute(
        user_actor,
        "tool_send_notification",
        {"title": "Cek Pompa", "body": "Pompa siap dijalankan", "notif_type": "alert"},
    )
    assert "SUKSES KIRIM NOTIFIKASI!" in notif_res
    notifs = await notification_repo.list_by_user(active_user.id)
    assert len(notifs) == 1
    assert "Cek Pompa" in await user_tools["tool_list_my_notifications"].ainvoke({})
    assert "SUKSES" in await user_tools["tool_mark_notification_read"].ainvoke(
        {"notification_id": str(notifs[0].id)}
    )

    fcm_del = await agent_executor.execute(
        user_actor, "tool_delete_fcm_device", {"device_id": str(fcm_dev.id)}
    )
    assert "SUKSES HAPUS PERANGKAT FCM!" in fcm_del
    assert await device_repo.list_by_user(active_user.id) == []

    # Standard user cannot escalate to admin executor actions
    denied = await agent_executor.execute(
        user_actor, "tool_admin_reset_user_password", {"user_id": str(admin_user.id)}
    )
    assert "GAGAL (403)" in denied

    # Admin receives admin tools and can reset user password & broadcast notifications
    admin_tools = {
        t.name: t
        for t in build_sera_tools(
            actor=admin_actor,
            message_id="msg-admin-1",
            services_scope=agent_services_scope,
            approvals=agent_approval_store,
            executor=agent_executor,
            tz=tz,
            approval_ttl_seconds=300,
        )
    }
    assert "tool_admin_list_users" in admin_tools
    assert "tool_admin_reset_user_password" in admin_tools
    assert "tool_broadcast_notification" in admin_tools
    assert active_user.email in await admin_tools["tool_admin_list_users"].ainvoke({})

    reset_res = await agent_executor.execute(
        admin_actor, "tool_admin_reset_user_password", {"user_id": str(active_user.id)}
    )
    assert "SUKSES RESET PASSWORD USER" in reset_res

    bcast_res = await agent_executor.execute(
        admin_actor,
        "tool_broadcast_notification",
        {"topic": "all_users", "title": "Maintenance", "body": "Sistem diperbarui"},
    )
    assert "SUKSES BROADCAST NOTIFIKASI" in bcast_res
    assert mqtt_publisher.published == []  # none published unless control_relay approved
    assert admin_actor.role == RoleUsers.ADMIN
    assert datetime.now(UTC) is not None
