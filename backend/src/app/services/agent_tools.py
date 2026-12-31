import json
import uuid
from collections.abc import AsyncIterator, Awaitable, Callable
from contextlib import AbstractAsyncContextManager, asynccontextmanager
from dataclasses import dataclass
from datetime import UTC, datetime, time, timedelta
from typing import Any, Literal
from uuid import UUID
from zoneinfo import ZoneInfo

import firebase_admin
from langchain_core.tools import BaseTool, tool
from pydantic import BaseModel, EmailStr, Field, field_validator
from redis.asyncio import Redis
from sqlalchemy.ext.asyncio import AsyncSession, async_sessionmaker

from app.config import Settings
from app.domain.agent import (
    AgentActionExecutorProtocol,
    AgentStreamItem,
    EventType,
    PendingApprovalRecord,
    PendingApprovalStoreProtocol,
)
from app.domain.auth import AuthServiceProtocol
from app.domain.device import DeviceServiceProtocol
from app.domain.exceptions import AppError, ForbiddenError
from app.domain.iot_device import IotDeviceServiceProtocol, MqttPublisherProtocol
from app.domain.notification import NotificationServiceProtocol
from app.domain.rag import CultivationRetriever
from app.domain.user import UserServiceProtocol
from app.models.auth import AuthenticatedUser, OtpReq, ResetPassword
from app.models.enums import (
    AndroidPriority,
    EnumDays,
    EventOtp,
    GenderUsers,
    RelayStatus,
    RoleUsers,
    StatusUsers,
)
from app.models.iot_device import (
    DeviceRelayCommand,
    DeviceRelaySchedulerCreate,
    DeviceRelaySchedulerUpdate,
    DeviceRelayUpdate,
    DeviceSensorUpdate,
    IotDeviceUpdate,
)
from app.models.notification import AndroidConfig, FcmMessage, FcmNotification
from app.models.user import UpdateUserReq, UserReq
from app.services.auth import AuthService
from app.services.device import DeviceService
from app.services.fcm_push import GoogleFcmPushService
from app.services.iot_device import IotDeviceService
from app.services.notification import NotificationService
from app.services.otp_sender import SmtpOtpSender
from app.services.otp_store import RedisOtpStore
from app.services.repositories.device_repository import SQLAlchemyDeviceRepository
from app.services.repositories.iot_device_repository import (
    SQLAlchemyDeviceFeatureRepository,
    SQLAlchemyDeviceRelayRepository,
    SQLAlchemyDeviceSchedulerRepository,
    SQLAlchemyDeviceSensorRepository,
    SQLAlchemyIotDeviceRepository,
)
from app.services.repositories.notification_repository import SQLAlchemyNotificationRepository
from app.services.repositories.token_repository import SQLAlchemyTokenRepository
from app.services.repositories.user_repository import SQLAlchemyUserRepository
from app.services.user import UserService
from app.utils.response import utc_timestamp

Weekday = Literal["Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"]
_DAYS = ("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
_TIME_PATTERN = r"^([01]\d|2[0-3]):[0-5]\d(:[0-5]\d)?$"
_SENSOR_UNITS = {"temperature": " °C", "humidity": " %"}
_SENSITIVE_ARG_KEYS = frozenset({"new_password", "verify_password", "password", "otp"})


@dataclass(slots=True)
class AgentServicesBundle:
    """Scoped native FastAPI services available to Sera tools during a single call."""

    iot_service: IotDeviceServiceProtocol
    user_service: UserServiceProtocol
    notification_service: NotificationServiceProtocol
    device_service: DeviceServiceProtocol
    auth_service: AuthServiceProtocol


AgentServicesScopeFactory = Callable[[], AbstractAsyncContextManager[AgentServicesBundle]]


def build_sqlalchemy_agent_services_factory(
    *,
    settings: Settings,
    session_factory: async_sessionmaker[AsyncSession] | None,
    redis_client: Redis | None,
    firebase_app: firebase_admin.App | None,
    mqtt_publisher: MqttPublisherProtocol,
) -> AgentServicesScopeFactory:
    """Create a per-tool-call async context manager opening an isolated DB session."""

    @asynccontextmanager
    async def _scope() -> AsyncIterator[AgentServicesBundle]:
        if session_factory is None:
            raise RuntimeError("Database session factory is not initialized")
        if redis_client is None:
            raise RuntimeError("Redis client is not initialized")

        async with session_factory() as session:
            user_repo = SQLAlchemyUserRepository(session=session)
            token_repo = SQLAlchemyTokenRepository(session=session)
            notif_repo = SQLAlchemyNotificationRepository(session=session)
            fcm_device_repo = SQLAlchemyDeviceRepository(session=session)
            fcm_push = GoogleFcmPushService(firebase_app=firebase_app)

            notification_service = NotificationService(
                notification_repo=notif_repo,
                device_repo=fcm_device_repo,
                user_repo=user_repo,
                fcm_push=fcm_push,
            )
            device_service = DeviceService(device_repo=fcm_device_repo, user_repo=user_repo)
            user_service = UserService(
                user_repo=user_repo,
                token_repo=token_repo,
                notification_service=notification_service,
            )
            auth_service = AuthService(
                settings=settings,
                user_repo=user_repo,
                token_repo=token_repo,
                otp_store=RedisOtpStore(redis_client=redis_client),
                otp_sender=SmtpOtpSender(settings=settings),
                notification_service=notification_service,
            )
            iot_service = IotDeviceService(
                feature_repo=SQLAlchemyDeviceFeatureRepository(session=session),
                device_repo=SQLAlchemyIotDeviceRepository(session=session),
                sensor_repo=SQLAlchemyDeviceSensorRepository(session=session),
                relay_repo=SQLAlchemyDeviceRelayRepository(session=session),
                scheduler_repo=SQLAlchemyDeviceSchedulerRepository(session=session),
                mqtt_publisher=mqtt_publisher,
            )
            yield AgentServicesBundle(
                iot_service=iot_service,
                user_service=user_service,
                notification_service=notification_service,
                device_service=device_service,
                auth_service=auth_service,
            )

    return _scope


# ------------------------------------------------------------------
# Timezone & formatting helpers
# ------------------------------------------------------------------


def shift_schedule_time(
    time_str: str,
    days: list[str],
    src: ZoneInfo | Any,
    dst: ZoneInfo | Any,
) -> tuple[time, list[EnumDays]]:
    """Convert HH:MM[:SS] + optional repeat weekdays between `src` and `dst` timezones."""
    parts = [int(p) for p in time_str.split(":")]
    hh, mm, ss = parts[0], parts[1], (parts[2] if len(parts) > 2 else 0)
    today = datetime.now(src).date()

    if not days:
        moved = datetime(today.year, today.month, today.day, hh, mm, ss, tzinfo=src).astimezone(dst)
        return moved.time().replace(tzinfo=None), []

    out_time: time | None = None
    out_days: list[EnumDays] = []
    for day in days:
        offset = (_DAYS.index(day) - today.weekday()) % 7
        moved = (
            datetime(today.year, today.month, today.day, hh, mm, ss, tzinfo=src)
            + timedelta(days=offset)
        ).astimezone(dst)
        if out_time is None:
            out_time = moved.time().replace(tzinfo=None)
        day_enum = EnumDays(_DAYS[moved.weekday()])
        if day_enum not in out_days:
            out_days.append(day_enum)
    assert out_time is not None
    return out_time, out_days


def format_utc_schedule_to_local(
    utc_time: time,
    utc_days: list[EnumDays],
    tz: ZoneInfo,
) -> tuple[str, list[str]]:
    """Convert UTC schedule time + repeat days into local time string and weekday names."""
    local_time, local_days = shift_schedule_time(
        utc_time.strftime("%H:%M:%S"),
        [day.value for day in utc_days],
        UTC,
        tz,
    )
    return local_time.strftime("%H:%M:%S"), [day.value for day in local_days]


def redact_approval_args(args: dict[str, Any]) -> dict[str, Any]:
    """Return a copy of tool arguments with sensitive credential fields masked."""
    return {k: ("***" if k in _SENSITIVE_ARG_KEYS else v) for k, v in args.items()}


def _parse_uuid(value: str, field_name: str = "id") -> UUID:
    try:
        return UUID(value)
    except ValueError as exc:
        raise ValueError(f"Format UUID '{field_name}' tidak valid: {value}") from exc


def _dump(data: Any) -> str:
    return json.dumps(data, indent=2, ensure_ascii=False, default=str)


# ------------------------------------------------------------------
# Pydantic input schemas for LangChain tools
# ------------------------------------------------------------------


class _RelayActionInput(BaseModel):
    device_id: str = Field(
        ...,
        description=(
            "UUID perangkat IoT (`device_id`). Jangan menebak; panggil "
            "`tool_get_my_devices` terlebih dahulu bila belum diketahui."
        ),
    )
    action: Literal["ON", "OFF"] = Field(
        ..., description="'ON' untuk menyalakan, 'OFF' untuk mematikan."
    )
    relays: list[str] = Field(
        ...,
        min_length=1,
        description=(
            "Daftar kode relay valid, mis. ['R1', 'R2']. Cek lewat `tool_get_relay_status`."
        ),
    )

    @field_validator("action", mode="before")
    @classmethod
    def _upper_action(cls, v: Any) -> Any:
        return v.strip().upper() if isinstance(v, str) else v

    @field_validator("relays", mode="after")
    @classmethod
    def _upper_relays(cls, v: list[str]) -> list[str]:
        return [r.strip().upper() for r in v]


class ControlRelayInput(_RelayActionInput):
    """Input untuk mengontrol relay secara langsung melalui MQTT."""

    duration: int | None = Field(
        default=None,
        ge=1,
        le=86400,
        description=(
            "OPSIONAL. Durasi status dalam DETIK (mis. 300 untuk 5 menit). "
            "Isi hanya jika pengguna menyebutkan durasi."
        ),
    )


class ScheduleRelayInput(_RelayActionInput):
    """Input untuk membuat jadwal otomasi relay baru."""

    name: str = Field(..., min_length=1, max_length=255, description="Nama jadwal (wajib).")
    time: str = Field(
        ...,
        pattern=_TIME_PATTERN,
        description=(
            "Waktu eksekusi format 24 jam 'HH:MM' atau 'HH:MM:SS' dalam WAKTU LOKAL pengguna. "
            "Sistem otomatis mengonversi ke UTC."
        ),
    )
    repeat: list[Weekday] = Field(
        default_factory=list,
        description=(
            "Hari pengulangan dalam bahasa Inggris PascalCase (mis. ['Monday', 'Thursday']). "
            "Kosongkan `[]` untuk jadwal sekali jalan (one-shot)."
        ),
    )
    duration: int = Field(
        default=60,
        ge=1,
        le=86400,
        description="Durasi eksekusi jadwal dalam DETIK (default 60 detik).",
    )
    is_enable: bool = Field(default=True, description="Aktifkan jadwal setelah dibuat.")

    @field_validator("time", mode="after")
    @classmethod
    def _normalize_time(cls, v: str) -> str:
        return v if v.count(":") == 2 else f"{v}:00"

    @field_validator("repeat", mode="before")
    @classmethod
    def _pascal_repeat(cls, v: Any) -> Any:
        return [str(x).strip().capitalize() for x in v] if isinstance(v, list) else v


class EditScheduleInput(ScheduleRelayInput):
    """Input untuk mengubah jadwal relay yang sudah ada."""

    schedule_id: str = Field(
        ...,
        min_length=1,
        description="UUID jadwal dari `tool_get_schedules`.",
    )


class DeleteScheduleInput(BaseModel):
    device_id: str = Field(..., description="UUID perangkat IoT.")
    schedule_id: str = Field(..., min_length=1, description="UUID jadwal yang akan dihapus.")


class UpdateDeviceInput(BaseModel):
    device_id: str = Field(..., description="UUID perangkat IoT.")
    name: str | None = Field(default=None, min_length=1, max_length=255)
    serial: str | None = Field(default=None, min_length=1, max_length=255)
    model: str | None = Field(default=None, min_length=1, max_length=255)
    feature: list[int] | None = None


class UpdateSensorInput(BaseModel):
    device_id: str = Field(..., description="UUID perangkat IoT.")
    sensor_id: str = Field(..., description="UUID sensor.")
    name: str | None = Field(default=None, min_length=1, max_length=50)
    model: str | None = Field(default=None, min_length=1, max_length=50)


class UpdateRelayInput(BaseModel):
    device_id: str = Field(..., description="UUID perangkat IoT.")
    relay_id: str = Field(..., description="UUID relay (bukan kode R1).")
    name: str | None = Field(default=None, min_length=1, max_length=50)
    description: str | None = Field(default=None, max_length=255)
    is_enable: bool | None = None


class UnbindDeviceInput(BaseModel):
    device_id: str = Field(..., description="UUID perangkat IoT yang akan dilepas dari akun user.")


class UpdateProfileInput(BaseModel):
    first_name: str | None = Field(default=None, min_length=1, max_length=100)
    last_name: str | None = Field(default=None, min_length=1, max_length=100)
    email: EmailStr | None = None
    gender: Literal["male", "female"] | None = None
    birthday: str | None = Field(
        default=None,
        description="Tanggal lahir ISO-8601 (mis. '2000-05-10T00:00:00Z').",
    )
    phone_number: str | None = Field(default=None, max_length=30)
    address: str | None = None


class RequestResetPasswordOtpInput(BaseModel):
    confirm_email: EmailStr | None = Field(
        default=None,
        description="Email akun sendiri (opsional; otomatis memakai email JWT pengguna).",
    )


class ResetPasswordWithOtpInput(BaseModel):
    otp: str = Field(..., min_length=6, max_length=6, description="Kode OTP 6 digit dari email.")
    new_password: str = Field(..., min_length=6, max_length=128, description="Password baru.")
    verify_password: str = Field(
        ..., min_length=6, max_length=128, description="Konfirmasi password baru."
    )


class DeleteNotificationInput(BaseModel):
    notification_id: str = Field(..., description="UUID notifikasi yang akan dihapus.")


class SendNotificationInput(BaseModel):
    title: str = Field(..., min_length=1, max_length=255)
    body: str = Field(..., min_length=1)
    notif_type: str = Field(default="general", min_length=1, max_length=100)
    target_user_id: str | None = Field(
        default=None,
        description="UUID user tujuan (opsional; user biasa hanya boleh ke diri sendiri).",
    )
    image_url: str | None = None


class BroadcastNotificationInput(BaseModel):
    topic: str = Field(..., min_length=1, max_length=100, description="Nama topik FCM broadcast.")
    title: str = Field(..., min_length=1, max_length=255)
    body: str = Field(..., min_length=1)
    notif_type: str = Field(default="announcement", min_length=1, max_length=100)
    image_url: str | None = None


class DeleteFcmDeviceInput(BaseModel):
    device_id: str = Field(..., description="UUID perangkat FCM terdaftar yang akan dihapus.")


class AdminCreateUserInput(BaseModel):
    first_name: str = Field(..., min_length=1, max_length=20)
    last_name: str = Field(..., min_length=1, max_length=50)
    email: EmailStr
    role: Literal["admin", "moderator", "user"] = "user"
    status: Literal["active", "inactive", "banned"] = "active"


class AdminUserIdInput(BaseModel):
    user_id: str = Field(..., description="UUID target user.")


class ApprovalIdInput(BaseModel):
    approval_id: str = Field(..., min_length=1, description="ID aksi tertunda yang dikonfirmasi.")
    reason: str | None = Field(default=None, max_length=500)


class SearchCultivationGuideInput(BaseModel):
    """Input untuk mencari standar operasional (SOP) budidaya greenhouse Serakarsa."""

    query: str = Field(
        ...,
        min_length=2,
        max_length=500,
        description=(
            "Topik atau pertanyaan SOP yang dicari, mis. 'ambang batas suhu fase generatif', "
            "'aturan pompa irigasi kelembapan tanah', atau 'penanganan stres panas'."
        ),
    )
    crop: str | None = Field(
        default=None,
        max_length=50,
        description=(
            "OPSIONAL. Filter nama komoditas tanaman (mis. 'cabai', 'bayam', 'melon'). "
            "Isi bila komoditas sudah diketahui agar hasil pencarian lebih akurat."
        ),
    )


# ------------------------------------------------------------------
# Native Action Executor (runs ONLY after human approval)
# ------------------------------------------------------------------


class NativeAgentActionExecutor:
    """Executes approved HITL actions directly against native FastAPI services."""

    def __init__(
        self,
        *,
        services_scope: AgentServicesScopeFactory,
        tz: ZoneInfo,
    ) -> None:
        self._services_scope = services_scope
        self._tz = tz

    async def execute(
        self,
        actor: AuthenticatedUser,
        tool_name: str,
        args: dict[str, Any],
    ) -> str:
        try:
            async with self._services_scope() as svc:
                return await self._dispatch(svc, actor, tool_name, args)
        except AppError as exc:
            return f"GAGAL ({exc.status_code}): {exc.message}"
        except ValueError as exc:
            return f"GAGAL (validasi): {exc}"

    async def _dispatch(
        self,
        svc: AgentServicesBundle,
        actor: AuthenticatedUser,
        tool_name: str,
        args: dict[str, Any],
    ) -> str:
        tz_label = datetime.now(self._tz).tzname() or str(self._tz)

        if tool_name == "tool_control_relay":
            device_id = _parse_uuid(str(args["device_id"]), "device_id")
            cmd = DeviceRelayCommand(
                relay=list(args["relays"]),
                status=RelayStatus(str(args["action"]).upper()),
                duration=args.get("duration"),
            )
            result = await svc.iot_service.control_relay(device_id, actor, cmd)
            return f"SUKSES KONTROL RELAY!\n{_dump(result.model_dump(mode='json'))}"

        if tool_name == "tool_schedule_relay":
            device_id = _parse_uuid(str(args["device_id"]), "device_id")
            utc_time, utc_days = shift_schedule_time(
                str(args["time"]), list(args.get("repeat") or []), self._tz, UTC
            )
            payload = DeviceRelaySchedulerCreate(
                name=str(args["name"]),
                relay=list(args["relays"]),
                status=str(args["action"]).upper(),
                time=utc_time,
                duration=int(args.get("duration", 60)),
                repeat=utc_days,
                is_enable=bool(args.get("is_enable", True)),
            )
            created = await svc.iot_service.add_scheduler(device_id, payload, actor)
            return (
                f"SUKSES BUAT JADWAL RELAY!\n"
                f"Waktu lokal ({tz_label}): {args['time']} | Ulang: {args.get('repeat') or []}\n"
                f"{_dump(created.model_dump(mode='json'))}"
            )

        if tool_name == "tool_edit_schedule":
            device_id = _parse_uuid(str(args["device_id"]), "device_id")
            schedule_id = _parse_uuid(str(args["schedule_id"]), "schedule_id")
            utc_time, utc_days = shift_schedule_time(
                str(args["time"]), list(args.get("repeat") or []), self._tz, UTC
            )
            edit_payload = DeviceRelaySchedulerUpdate(
                name=str(args["name"]),
                relay=list(args["relays"]),
                status=str(args["action"]).upper(),
                time=utc_time,
                duration=int(args.get("duration", 60)),
                repeat=utc_days,
                is_enable=bool(args.get("is_enable", True)),
            )
            updated = await svc.iot_service.update_scheduler(
                device_id, schedule_id, edit_payload, actor
            )
            return (
                f"SUKSES EDIT JADWAL RELAY!\n"
                f"Waktu lokal ({tz_label}): {args['time']} | Ulang: {args.get('repeat') or []}\n"
                f"{_dump(updated.model_dump(mode='json'))}"
            )

        if tool_name == "tool_delete_schedule":
            device_id = _parse_uuid(str(args["device_id"]), "device_id")
            schedule_id = _parse_uuid(str(args["schedule_id"]), "schedule_id")
            deleted = await svc.iot_service.delete_scheduler(device_id, schedule_id, actor)
            return f"SUKSES HAPUS JADWAL!\n{_dump(deleted.model_dump(mode='json'))}"

        if tool_name == "tool_update_device":
            device_id = _parse_uuid(str(args["device_id"]), "device_id")
            dev_payload = IotDeviceUpdate(
                name=args.get("name"),
                serial=args.get("serial"),
                model=args.get("model"),
                feature=args.get("feature"),
            )
            updated_dev = await svc.iot_service.update_device(device_id, dev_payload, actor)
            return f"SUKSES UPDATE PERANGKAT!\n{_dump(updated_dev.model_dump(mode='json'))}"

        if tool_name == "tool_update_sensor":
            device_id = _parse_uuid(str(args["device_id"]), "device_id")
            sensor_id = _parse_uuid(str(args["sensor_id"]), "sensor_id")
            sensor_payload = DeviceSensorUpdate(name=args.get("name"), model=args.get("model"))
            updated_sensor = await svc.iot_service.update_sensor(
                device_id, sensor_id, actor, sensor_payload
            )
            return f"SUKSES UPDATE SENSOR!\n{_dump(updated_sensor.model_dump(mode='json'))}"

        if tool_name == "tool_update_relay":
            device_id = _parse_uuid(str(args["device_id"]), "device_id")
            relay_id = _parse_uuid(str(args["relay_id"]), "relay_id")
            relay_payload = DeviceRelayUpdate(
                name=args.get("name"),
                description=args.get("description"),
                is_enable=args.get("is_enable"),
            )
            updated_relay = await svc.iot_service.update_relay(
                device_id, relay_id, actor, relay_payload
            )
            return f"SUKSES UPDATE RELAY!\n{_dump(updated_relay.model_dump(mode='json'))}"

        if tool_name == "tool_unbind_device":
            device_id = _parse_uuid(str(args["device_id"]), "device_id")
            unbound = await svc.iot_service.delete_user(device_id, actor)
            return f"SUKSES LEPAS PERANGKAT!\n{_dump(unbound.model_dump(mode='json'))}"

        if tool_name == "tool_update_my_profile":
            birthday_dt = (
                datetime.fromisoformat(str(args["birthday"]).replace("Z", "+00:00"))
                if args.get("birthday")
                else None
            )
            gender_val = GenderUsers(args["gender"]) if args.get("gender") else None
            prof_payload = UpdateUserReq(
                first_name=args.get("first_name"),
                last_name=args.get("last_name"),
                email=args.get("email"),
                gender=gender_val,
                birthday=birthday_dt,
                phone_number=args.get("phone_number"),
                address=args.get("address"),
            )
            updated_prof = await svc.user_service.update_profile(actor.user_id, prof_payload)
            return f"SUKSES UPDATE PROFIL!\n{_dump(updated_prof.model_dump(mode='json'))}"

        if tool_name == "tool_request_reset_password_otp":
            otp_res = await svc.auth_service.request_otp(
                OtpReq(event=EventOtp.RESET_PASSWORD, email=actor.email)
            )
            return f"SUKSES KIRIM OTP RESET PASSWORD!\n{_dump(otp_res.model_dump(mode='json'))}"

        if tool_name == "tool_reset_password_with_otp":
            reset_payload = ResetPassword(
                email=actor.email,
                otp=str(args["otp"]),
                new_password=str(args["new_password"]),
                verify_password=str(args["verify_password"]),
            )
            await svc.auth_service.reset_password_verify(reset_payload)
            return (
                f"SUKSES RESET PASSWORD untuk akun {actor.email}. "
                "Semua sesi lama telah dicabut; silakan login ulang dengan password baru."
            )

        if tool_name == "tool_mark_all_notifications_read":
            await svc.notification_service.mark_all_as_read(actor.user_id)
            return "SUKSES: Semua notifikasi telah ditandai sebagai sudah dibaca."

        if tool_name == "tool_delete_notification":
            notif_id = _parse_uuid(str(args["notification_id"]), "notification_id")
            deleted_notif = await svc.notification_service.delete_notification(
                notif_id, actor.user_id
            )
            return f"SUKSES HAPUS NOTIFIKASI!\n{_dump(deleted_notif.model_dump(mode='json'))}"

        if tool_name == "tool_send_notification":
            target_id_raw = args.get("target_user_id")
            target_user_id = (
                _parse_uuid(str(target_id_raw), "target_user_id")
                if target_id_raw
                else actor.user_id
            )
            if target_user_id != actor.user_id and actor.role != RoleUsers.ADMIN:
                raise ForbiddenError("Hanya admin yang dapat mengirim notifikasi ke pengguna lain.")
            notif_type = str(args.get("notif_type") or "general")
            msg = FcmMessage(
                type=notif_type,
                notification=FcmNotification(
                    type=notif_type,
                    title=str(args["title"]),
                    body=str(args["body"]),
                    image_url=args.get("image_url"),
                ),
                android=AndroidConfig(priority=AndroidPriority.HIGH),
            )
            sent = await svc.notification_service.create_user_notification(target_user_id, msg)
            return f"SUKSES KIRIM NOTIFIKASI!\n{_dump(sent.model_dump(mode='json'))}"

        if tool_name == "tool_broadcast_notification":
            if actor.role != RoleUsers.ADMIN:
                raise ForbiddenError("Hanya admin yang dapat melakukan broadcast notifikasi.")
            notif_type = str(args.get("notif_type") or "announcement")
            bcast = FcmMessage(
                type=notif_type,
                topic=str(args["topic"]),
                notification=FcmNotification(
                    type=notif_type,
                    title=str(args["title"]),
                    body=str(args["body"]),
                    image_url=args.get("image_url"),
                ),
                android=AndroidConfig(priority=AndroidPriority.HIGH),
            )
            summary_msg = await svc.notification_service.broadcast_topic_notification(bcast)
            return f"SUKSES BROADCAST NOTIFIKASI: {summary_msg}"

        if tool_name == "tool_delete_fcm_device":
            fcm_dev_id = _parse_uuid(str(args["device_id"]), "device_id")
            deleted_fcm = await svc.device_service.delete_device(fcm_dev_id, actor.user_id)
            return f"SUKSES HAPUS PERANGKAT FCM!\n{_dump(deleted_fcm.model_dump(mode='json'))}"

        if tool_name == "tool_admin_create_user":
            if actor.role != RoleUsers.ADMIN:
                raise ForbiddenError("Hanya admin yang dapat membuat user baru.")
            created_user = await svc.user_service.create_user(
                UserReq(
                    first_name=str(args["first_name"]),
                    last_name=str(args["last_name"]),
                    email=str(args["email"]),
                    role=RoleUsers(str(args.get("role", "user"))),
                    status=StatusUsers(str(args.get("status", "active"))),
                )
            )
            return f"SUKSES BUAT USER BARU!\n{_dump(created_user.model_dump(mode='json'))}"

        if tool_name == "tool_admin_delete_user":
            if actor.role != RoleUsers.ADMIN:
                raise ForbiddenError("Hanya admin yang dapat menghapus user.")
            target_uid = _parse_uuid(str(args["user_id"]), "user_id")
            deleted_user = await svc.user_service.delete_user(target_uid)
            return f"SUKSES HAPUS USER!\n{_dump(deleted_user.model_dump(mode='json'))}"

        if tool_name == "tool_admin_reset_user_password":
            if actor.role != RoleUsers.ADMIN:
                raise ForbiddenError("Hanya admin yang dapat mereset password user lain.")
            target_uid = _parse_uuid(str(args["user_id"]), "user_id")
            reset_user = await svc.user_service.reset_user_password(target_uid)
            return (
                f"SUKSES RESET PASSWORD USER (password direset ke email user)!\n"
                f"{_dump(reset_user.model_dump(mode='json'))}"
            )

        return f"GAGAL: Tool '{tool_name}' tidak dikenali oleh executor."


# ------------------------------------------------------------------
# Sera Tool Builder (Full-API Native + Hybrid HITL)
# ------------------------------------------------------------------


def build_sera_tools(
    *,
    actor: AuthenticatedUser,
    message_id: str,
    services_scope: AgentServicesScopeFactory,
    approvals: PendingApprovalStoreProtocol,
    executor: AgentActionExecutorProtocol,
    tz: ZoneInfo,
    approval_ttl_seconds: int,
    rag_retriever: CultivationRetriever | None = None,
    on_event: Callable[[AgentStreamItem], Awaitable[None]] | None = None,
) -> list[BaseTool]:
    """Build role-scoped native FastAPI tools for Sera with Hybrid HITL guardrails."""
    tz_label = datetime.now(tz).tzname() or str(tz)
    user_id_str = str(actor.user_id)

    async def _propose(tool_name: str, summary: str, args: dict[str, Any]) -> str:
        now = datetime.now(UTC)
        expires_at = (
            (now + timedelta(seconds=approval_ttl_seconds)).isoformat().replace("+00:00", "Z")
        )
        record = PendingApprovalRecord(
            approval_id=uuid.uuid4().hex,
            user_id=user_id_str,
            message_id=message_id,
            tool_name=tool_name,
            summary=summary,
            args=args,
            created_at=utc_timestamp(),
            expires_at=expires_at,
        )
        await approvals.save(record, ttl_seconds=approval_ttl_seconds)
        safe_args = redact_approval_args(args)
        if on_event is not None:
            await on_event(
                AgentStreamItem(
                    type=EventType.APPROVAL_REQUIRED,
                    content=summary,
                    metadata={
                        "approval_id": record.approval_id,
                        "tool_name": record.tool_name,
                        "summary": record.summary,
                        "args": safe_args,
                        "expires_at": record.expires_at,
                    },
                )
            )
        return (
            f"MENUNGGU_PERSETUJUAN_MANUSIA (approval_id={record.approval_id}): {summary}. "
            f"Aksi BELUM dieksekusi. Jelaskan rincian rencana aksi ini kepada pengguna dan "
            f"minta konfirmasi (pengguna bisa klik Setujui/Tolak di aplikasi atau membalas "
            f"setuju/batal di chat berikutnya). JANGAN panggil tool_confirm_pending_action "
            f"pada giliran ini."
        )

    # =================== KNOWLEDGE BASE (RAG SOP BUDIDAYA) ===================

    @tool("search_cultivation_guide", args_schema=SearchCultivationGuideInput)
    async def search_cultivation_guide(query: str, crop: str | None = None) -> str:
        """Mencari panduan budidaya (SOP) greenhouse terkurasi: ambang batas sensor per fase
        tanam, rekomendasi durasi/kondisi relay, dan penanganan anomali."""
        if rag_retriever is None:
            return "GAGAL: Basis pengetahuan panduan budidaya (RAG) sedang tidak aktif."
        try:
            chunks = await rag_retriever.search(query, crop=crop)
        except Exception as exc:
            return f"GAGAL mencari panduan budidaya: {exc}"

        if not chunks:
            available = rag_retriever.available_crops()
            avail_text = ", ".join(available) if available else "belum tersedia"
            return (
                f"KOSONG: Tidak ditemukan potongan SOP yang cocok untuk query '{query}'"
                f"{f' pada komoditas {crop}' if crop else ''}. "
                f"Komoditas yang tersedia di SOP saat ini: {avail_text}."
            )

        blocks: list[str] = []
        for idx, chunk in enumerate(chunks, start=1):
            blocks.append(
                f"[{idx}] Sumber: {chunk.source} | Komoditas: {chunk.crop} | "
                f"Bagian: {chunk.section}\n{chunk.content}"
            )
        return "REFERENSI SOP BUDIDAYA SERAKARSA:\n\n" + "\n\n---\n\n".join(blocks)

    # =================== IoT READ-ONLY TOOLS ===================

    @tool("tool_get_my_devices")
    async def get_my_devices() -> str:
        """Mengecek daftar perangkat IoT milik pengguna saat ini.
        SELALU panggil tool ini pertama kali jika `device_id` belum diketahui."""
        try:
            async with services_scope() as svc:
                devices = await svc.iot_service.get_user_all_device(actor)
        except AppError as exc:
            return f"GAGAL: {exc.message}"
        if not devices:
            return "KOSONG: Anda belum memiliki perangkat IoT yang terhubung ke akun ini."
        lines = [
            f"- ID: {d.id} | Nama: {d.name} | Model: {d.model} "
            f"| Serial: {d.serial} | Fitur: {d.feature}"
            for d in devices
        ]
        return "DAFTAR PERANGKAT IOT ANDA:\n" + "\n".join(lines)

    @tool("tool_get_sensors")
    async def get_sensors(device_id: str) -> str:
        """Mengecek daftar sensor beserta pembacaan telemetri terakhir pada perangkat IoT."""
        try:
            dev_uuid = _parse_uuid(device_id, "device_id")
            async with services_scope() as svc:
                sensors = await svc.iot_service.get_all_sensor_user(dev_uuid, actor)
        except (AppError, ValueError) as exc:
            return f"GAGAL: {exc}"
        if not sensors:
            return "KOSONG: Tidak ada sensor terdaftar pada perangkat ini."
        lines = []
        for s in sensors:
            values = s.data if isinstance(s.data, dict) else {}
            readings = (
                ", ".join(f"{k}: {v}{_SENSOR_UNITS.get(k, '')}" for k, v in values.items())
                or "belum ada data"
            )
            lines.append(
                f"- ID: {s.id} | Nama: {s.name} | Model: {s.model} | "
                f"Nilai: {readings} | Diperbarui: {s.updated_at}"
            )
        return "DATA SENSOR:\n" + "\n".join(lines)

    @tool("tool_get_relay_status")
    async def get_relay_status(device_id: str) -> str:
        """Mengecek daftar relay/aktuator pada perangkat IoT beserta kode dan status ON/OFF."""
        try:
            dev_uuid = _parse_uuid(device_id, "device_id")
            async with services_scope() as svc:
                relays = await svc.iot_service.get_all_relay(dev_uuid, actor)
        except (AppError, ValueError) as exc:
            return f"GAGAL: {exc}"
        if not relays:
            return "KOSONG: Tidak ada relay terdaftar pada perangkat ini."
        lines = [
            f"- Relay UUID: {r.id} | Kode: {r.relay} | Nama: {r.name} | "
            f"Deskripsi: {r.description or '-'} | Status: {r.status} | Aktif: {r.is_enable}"
            for r in relays
        ]
        return "STATUS RELAY:\n" + "\n".join(lines)

    @tool("tool_get_schedules")
    async def get_schedules(device_id: str) -> str:
        """Mengecek daftar jadwal otomasi relay perangkat IoT (ditampilkan dalam waktu lokal)."""
        try:
            dev_uuid = _parse_uuid(device_id, "device_id")
            async with services_scope() as svc:
                scheds = await svc.iot_service.get_all_scheduler(dev_uuid, actor)
        except (AppError, ValueError) as exc:
            return f"GAGAL: {exc}"
        if not scheds:
            return "KOSONG: Belum ada jadwal relay pada perangkat ini."
        lines = []
        for s in scheds:
            local_time, local_days = format_utc_schedule_to_local(s.time, s.repeat, tz)
            repeat_label = local_days if local_days else "sekali jalan (one-shot)"
            lines.append(
                f"- ID: {s.id} | Nama: {s.name or '(tanpa nama)'} | Relay: {s.relay} | "
                f"Aksi: {s.status} | Waktu: {local_time} {tz_label} | Durasi: {s.duration} detik | "
                f"Ulang: {repeat_label} | Aktif: {s.is_enable}"
            )
        return f"DAFTAR JADWAL RELAY (waktu dalam {tz_label}):\n" + "\n".join(lines)

    # =================== IoT MUTATION TOOLS (HITL) ===================

    @tool("tool_control_relay", args_schema=ControlRelayInput)
    async def control_relay(
        device_id: str, action: str, relays: list[str], duration: int | None = None
    ) -> str:
        """Mengajukan perintah ON/OFF relay secara langsung (memerlukan persetujuan manusia)."""
        dur_text = f" selama {duration} detik" if duration is not None else ""
        summary = f"Mengubah relay {relays} pada perangkat {device_id} menjadi {action}{dur_text}"
        return await _propose(
            "tool_control_relay",
            summary,
            {"device_id": device_id, "action": action, "relays": relays, "duration": duration},
        )

    @tool("tool_schedule_relay", args_schema=ScheduleRelayInput)
    async def schedule_relay(
        device_id: str,
        name: str,
        action: str,
        relays: list[str],
        time: str,
        repeat: list[str] | None = None,
        duration: int = 60,
        is_enable: bool = True,
    ) -> str:
        """Mengajukan pembuatan jadwal otomasi relay baru (memerlukan persetujuan manusia)."""
        repeat_list = list(repeat or [])
        repeat_text = ", ".join(repeat_list) if repeat_list else "sekali jalan (one-shot)"
        summary = (
            f"Membuat jadwal '{name}' pada perangkat {device_id}: relay {relays} -> {action} "
            f"pukul {time} {tz_label} ({repeat_text}), durasi {duration} detik"
        )
        return await _propose(
            "tool_schedule_relay",
            summary,
            {
                "device_id": device_id,
                "name": name,
                "action": action,
                "relays": relays,
                "time": time,
                "repeat": repeat_list,
                "duration": duration,
                "is_enable": is_enable,
            },
        )

    @tool("tool_edit_schedule", args_schema=EditScheduleInput)
    async def edit_schedule(
        device_id: str,
        schedule_id: str,
        name: str,
        action: str,
        relays: list[str],
        time: str,
        repeat: list[str] | None = None,
        duration: int = 60,
        is_enable: bool = True,
    ) -> str:
        """Mengajukan perubahan jadwal relay yang sudah ada (memerlukan persetujuan manusia)."""
        repeat_list = list(repeat or [])
        repeat_text = ", ".join(repeat_list) if repeat_list else "sekali jalan (one-shot)"
        summary = (
            f"Mengubah jadwal {schedule_id} ('{name}') pada perangkat {device_id}: "
            f"relay {relays} -> {action} pukul {time} {tz_label} ({repeat_text}), "
            f"durasi {duration} detik, aktif={is_enable}"
        )
        return await _propose(
            "tool_edit_schedule",
            summary,
            {
                "device_id": device_id,
                "schedule_id": schedule_id,
                "name": name,
                "action": action,
                "relays": relays,
                "time": time,
                "repeat": repeat_list,
                "duration": duration,
                "is_enable": is_enable,
            },
        )

    @tool("tool_delete_schedule", args_schema=DeleteScheduleInput)
    async def delete_schedule(device_id: str, schedule_id: str) -> str:
        """Mengajukan penghapusan permanen jadwal relay (memerlukan persetujuan manusia)."""
        summary = f"Menghapus jadwal relay {schedule_id} pada perangkat {device_id}"
        return await _propose(
            "tool_delete_schedule",
            summary,
            {"device_id": device_id, "schedule_id": schedule_id},
        )

    @tool("tool_update_device", args_schema=UpdateDeviceInput)
    async def update_device(
        device_id: str,
        name: str | None = None,
        serial: str | None = None,
        model: str | None = None,
        feature: list[int] | None = None,
    ) -> str:
        """Mengajukan perubahan nama/informasi perangkat IoT (memerlukan persetujuan manusia)."""
        args: dict[str, Any] = {
            "device_id": device_id,
            "name": name,
            "serial": serial,
            "model": model,
            "feature": feature,
        }
        changed = {k: v for k, v in args.items() if k != "device_id" and v is not None}
        summary = f"Memperbarui perangkat IoT {device_id} dengan perubahan {changed}"
        return await _propose("tool_update_device", summary, args)

    @tool("tool_update_sensor", args_schema=UpdateSensorInput)
    async def update_sensor(
        device_id: str,
        sensor_id: str,
        name: str | None = None,
        model: str | None = None,
    ) -> str:
        """Mengajukan perubahan nama/model sensor IoT (memerlukan persetujuan manusia)."""
        args = {"device_id": device_id, "sensor_id": sensor_id, "name": name, "model": model}
        summary = f"Memperbarui sensor {sensor_id} pada perangkat {device_id}"
        return await _propose("tool_update_sensor", summary, args)

    @tool("tool_update_relay", args_schema=UpdateRelayInput)
    async def update_relay(
        device_id: str,
        relay_id: str,
        name: str | None = None,
        description: str | None = None,
        is_enable: bool | None = None,
    ) -> str:
        """Mengajukan perubahan konfigurasi relay IoT (memerlukan persetujuan manusia)."""
        args = {
            "device_id": device_id,
            "relay_id": relay_id,
            "name": name,
            "description": description,
            "is_enable": is_enable,
        }
        summary = f"Memperbarui konfigurasi relay {relay_id} pada perangkat {device_id}"
        return await _propose("tool_update_relay", summary, args)

    @tool("tool_unbind_device", args_schema=UnbindDeviceInput)
    async def unbind_device(device_id: str) -> str:
        """Mengajukan pelepasan keterikatan akun dari perangkat IoT (memerlukan persetujuan)."""
        summary = f"Melepas perangkat IoT {device_id} dari akun Anda"
        return await _propose("tool_unbind_device", summary, {"device_id": device_id})

    # =================== PROFILE & AUTH TOOLS ===================

    @tool("tool_get_my_profile")
    async def get_my_profile() -> str:
        """Mengecek informasi profil akun pengguna saat ini."""
        try:
            async with services_scope() as svc:
                profile = await svc.user_service.get_profile(actor.user_id)
        except AppError as exc:
            return f"GAGAL: {exc.message}"
        return f"PROFIL ANDA:\n{_dump(profile.model_dump(mode='json'))}"

    @tool("tool_update_my_profile", args_schema=UpdateProfileInput)
    async def update_my_profile(
        first_name: str | None = None,
        last_name: str | None = None,
        email: str | None = None,
        gender: str | None = None,
        birthday: str | None = None,
        phone_number: str | None = None,
        address: str | None = None,
    ) -> str:
        """Mengajukan perubahan profil akun pengguna saat ini (memerlukan persetujuan)."""
        args: dict[str, Any] = {
            "first_name": first_name,
            "last_name": last_name,
            "email": email,
            "gender": gender,
            "birthday": birthday,
            "phone_number": phone_number,
            "address": address,
        }
        changed = {k: v for k, v in args.items() if v is not None}
        if not changed:
            return "GAGAL: Tidak ada field profil yang diubah."
        summary = f"Memperbarui profil akun Anda: {changed}"
        return await _propose("tool_update_my_profile", summary, args)

    @tool("tool_request_reset_password_otp", args_schema=RequestResetPasswordOtpInput)
    async def request_reset_password_otp(confirm_email: str | None = None) -> str:
        """Mengajukan pengiriman OTP reset password ke email pengguna (memerlukan persetujuan)."""
        _ = confirm_email
        summary = f"Mengirim kode OTP reset password ke email {actor.email}"
        return await _propose(
            "tool_request_reset_password_otp",
            summary,
            {"email": actor.email},
        )

    @tool("tool_reset_password_with_otp", args_schema=ResetPasswordWithOtpInput)
    async def reset_password_with_otp(otp: str, new_password: str, verify_password: str) -> str:
        """Mengajukan reset password akun dengan OTP 6 digit (memerlukan persetujuan manusia)."""
        if new_password != verify_password:
            return "GAGAL: Konfirmasi password tidak cocok dengan password baru."
        summary = (
            f"Mereset password akun {actor.email} menggunakan kode OTP "
            "(semua sesi aktif akan dicabut)"
        )
        return await _propose(
            "tool_reset_password_with_otp",
            summary,
            {
                "otp": otp,
                "new_password": new_password,
                "verify_password": verify_password,
            },
        )

    # =================== NOTIFICATIONS & FCM DEVICES ===================

    @tool("tool_list_my_notifications")
    async def list_my_notifications() -> str:
        """Mengecek daftar notifikasi milik pengguna saat ini."""
        try:
            async with services_scope() as svc:
                notifs = await svc.notification_service.list_notifications(actor.user_id)
        except AppError as exc:
            return f"GAGAL: {exc.message}"
        if not notifs:
            return "KOSONG: Anda belum memiliki notifikasi."
        lines = [
            f"- ID: {n.id} | Tipe: {n.type} | Judul: {n.title} | Isi: {n.body} | "
            f"Dibaca: {n.is_read} | Waktu: {n.created_at}"
            for n in notifs
        ]
        return "DAFTAR NOTIFIKASI ANDA:\n" + "\n".join(lines)

    @tool("tool_mark_notification_read")
    async def mark_notification_read(notification_id: str) -> str:
        """Menandai satu notifikasi tertentu sebagai sudah dibaca."""
        try:
            nid = _parse_uuid(notification_id, "notification_id")
            async with services_scope() as svc:
                updated = await svc.notification_service.mark_as_read(nid, actor.user_id)
        except (AppError, ValueError) as exc:
            return f"GAGAL: {exc}"
        return f"SUKSES: Notifikasi '{updated.title}' ({updated.id}) ditandai sudah dibaca."

    @tool("tool_mark_all_notifications_read")
    async def mark_all_notifications_read() -> str:
        """Mengajukan penandaan semua notifikasi sebagai sudah dibaca (memerlukan persetujuan)."""
        return await _propose(
            "tool_mark_all_notifications_read",
            "Menandai semua notifikasi Anda sebagai sudah dibaca",
            {},
        )

    @tool("tool_delete_notification", args_schema=DeleteNotificationInput)
    async def delete_notification(notification_id: str) -> str:
        """Mengajukan penghapusan satu notifikasi (memerlukan persetujuan manusia)."""
        return await _propose(
            "tool_delete_notification",
            f"Menghapus notifikasi {notification_id}",
            {"notification_id": notification_id},
        )

    @tool("tool_send_notification", args_schema=SendNotificationInput)
    async def send_notification(
        title: str,
        body: str,
        notif_type: str = "general",
        target_user_id: str | None = None,
        image_url: str | None = None,
    ) -> str:
        """Mengajukan pengiriman notifikasi in-app & FCM push (memerlukan persetujuan manusia)."""
        target_label = target_user_id or user_id_str
        summary = f"Mengirim notifikasi '{title}' (tipe={notif_type}) ke user {target_label}"
        return await _propose(
            "tool_send_notification",
            summary,
            {
                "title": title,
                "body": body,
                "notif_type": notif_type,
                "target_user_id": target_user_id,
                "image_url": image_url,
            },
        )

    @tool("tool_list_fcm_devices")
    async def list_fcm_devices() -> str:
        """Mengecek daftar perangkat ponsel/FCM terdaftar untuk notifikasi push pengguna."""
        try:
            async with services_scope() as svc:
                devices = await svc.device_service.list_devices(actor.user_id)
        except AppError as exc:
            return f"GAGAL: {exc.message}"
        if not devices:
            return "KOSONG: Belum ada perangkat FCM terdaftar."
        lines = [
            f"- ID: {d.id} | Nama: {d.name} | Platform: {d.platform} | Diperbarui: {d.updated_at}"
            for d in devices
        ]
        return "DAFTAR PERANGKAT FCM ANDA:\n" + "\n".join(lines)

    @tool("tool_delete_fcm_device", args_schema=DeleteFcmDeviceInput)
    async def delete_fcm_device(device_id: str) -> str:
        """Mengajukan penghapusan perangkat FCM terdaftar (memerlukan persetujuan manusia)."""
        return await _propose(
            "tool_delete_fcm_device",
            f"Menghapus perangkat FCM terdaftar {device_id}",
            {"device_id": device_id},
        )

    # =================== HITL CONVERSATIONAL RESOLUTION TOOLS ===================

    @tool("tool_list_pending_approvals")
    async def list_pending_approvals() -> str:
        """Melihat daftar aksi yang saat ini menunggu persetujuan pengguna."""
        pending = await approvals.list_for_user(user_id_str)
        if not pending:
            return "KOSONG: Tidak ada aksi yang menunggu persetujuan."
        lines = [
            f"- approval_id: {p.approval_id} | Tool: {p.tool_name} | Ringkasan: {p.summary} | "
            f"Kedaluwarsa: {p.expires_at}"
            for p in pending
        ]
        return "AKSI MENUNGGU PERSETUJUAN:\n" + "\n".join(lines)

    @tool("tool_confirm_pending_action", args_schema=ApprovalIdInput)
    async def confirm_pending_action(approval_id: str, reason: str | None = None) -> str:
        """Mengeksekusi aksi tertunda setelah pengguna menyetujui secara eksplisit di chat."""
        existing = await approvals.get(user_id_str, approval_id)
        if existing is None:
            return (
                f"GAGAL: Aksi dengan approval_id '{approval_id}' "
                "tidak ditemukan atau sudah kedaluwarsa."
            )
        if existing.message_id == message_id:
            return (
                "DITOLAK_HITL: Aksi ini baru diajukan pada giliran yang sama. "
                "Tunggu persetujuan eksplisit dari pengguna sebelum mengeksekusi."
            )
        consumed = await approvals.pop(user_id_str, approval_id)
        if consumed is None:
            return f"GAGAL: Aksi '{approval_id}' sudah diproses sebelumnya."
        result_text = await executor.execute(actor, consumed.tool_name, consumed.args)
        if on_event is not None:
            await on_event(
                AgentStreamItem(
                    type=EventType.APPROVAL_RESOLVED,
                    content=result_text,
                    metadata={
                        "approval_id": consumed.approval_id,
                        "tool_name": consumed.tool_name,
                        "summary": consumed.summary,
                        "status": "approved",
                        "reason": reason,
                    },
                )
            )
        return result_text

    @tool("tool_reject_pending_action", args_schema=ApprovalIdInput)
    async def reject_pending_action(approval_id: str, reason: str | None = None) -> str:
        """Membatalkan aksi tertunda ketika pengguna menolak atau membatalkan lewat chat."""
        consumed = await approvals.pop(user_id_str, approval_id)
        if consumed is None:
            return (
                f"GAGAL: Aksi dengan approval_id '{approval_id}' "
                "tidak ditemukan atau sudah kedaluwarsa."
            )
        cancel_msg = f"DIBATALKAN: Aksi '{consumed.summary}' telah dibatalkan oleh pengguna."
        if reason:
            cancel_msg = f"{cancel_msg} Alasan: {reason}"
        if on_event is not None:
            await on_event(
                AgentStreamItem(
                    type=EventType.APPROVAL_RESOLVED,
                    content=cancel_msg,
                    metadata={
                        "approval_id": consumed.approval_id,
                        "tool_name": consumed.tool_name,
                        "summary": consumed.summary,
                        "status": "rejected",
                        "reason": reason,
                    },
                )
            )
        return cancel_msg

    tools: list[BaseTool] = [
        search_cultivation_guide,
        get_my_devices,
        get_sensors,
        get_relay_status,
        get_schedules,
        control_relay,
        schedule_relay,
        edit_schedule,
        delete_schedule,
        update_device,
        update_sensor,
        update_relay,
        unbind_device,
        get_my_profile,
        update_my_profile,
        request_reset_password_otp,
        reset_password_with_otp,
        list_my_notifications,
        mark_notification_read,
        mark_all_notifications_read,
        delete_notification,
        send_notification,
        list_fcm_devices,
        delete_fcm_device,
        list_pending_approvals,
        confirm_pending_action,
        reject_pending_action,
    ]

    # =================== ADMIN-ONLY TOOLS ===================
    if actor.role == RoleUsers.ADMIN:

        @tool("tool_admin_list_users")
        async def admin_list_users() -> str:
            """[Admin] Melihat daftar seluruh pengguna di platform Serakarsa."""
            try:
                async with services_scope() as svc:
                    users = await svc.user_service.list_users()
            except AppError as exc:
                return f"GAGAL: {exc.message}"
            if not users:
                return "KOSONG: Belum ada pengguna terdaftar."
            lines = [
                f"- ID: {u.id} | Nama: {u.first_name} {u.last_name} | Email: {u.email} | "
                f"Role: {u.role} | Status: {u.status}"
                for u in users
            ]
            return "DAFTAR USER PLATFORM:\n" + "\n".join(lines)

        @tool("tool_admin_create_user", args_schema=AdminCreateUserInput)
        async def admin_create_user(
            first_name: str,
            last_name: str,
            email: str,
            role: str = "user",
            status: str = "active",
        ) -> str:
            """[Admin] Mengajukan pembuatan akun user baru (memerlukan persetujuan manusia)."""
            summary = (
                f"[Admin] Membuat user baru {first_name} {last_name} "
                f"({email}, role={role}, status={status})"
            )
            return await _propose(
                "tool_admin_create_user",
                summary,
                {
                    "first_name": first_name,
                    "last_name": last_name,
                    "email": email,
                    "role": role,
                    "status": status,
                },
            )

        @tool("tool_admin_delete_user", args_schema=AdminUserIdInput)
        async def admin_delete_user(user_id: str) -> str:
            """[Admin] Mengajukan penghapusan permanen akun user (memerlukan persetujuan)."""
            return await _propose(
                "tool_admin_delete_user",
                f"[Admin] Menghapus permanen akun user {user_id}",
                {"user_id": user_id},
            )

        @tool("tool_admin_reset_user_password", args_schema=AdminUserIdInput)
        async def admin_reset_user_password(user_id: str) -> str:
            """[Admin] Mengajukan reset password user + cabut sesi aktif (perlu persetujuan)."""
            return await _propose(
                "tool_admin_reset_user_password",
                f"[Admin] Mereset password user {user_id} dan mencabut seluruh sesi aktifnya",
                {"user_id": user_id},
            )

        @tool("tool_admin_list_all_devices")
        async def admin_list_all_devices() -> str:
            """[Admin] Melihat seluruh perangkat IoT di platform."""
            try:
                async with services_scope() as svc:
                    devices = await svc.iot_service.get_all_device()
            except AppError as exc:
                return f"GAGAL: {exc.message}"
            if not devices:
                return "KOSONG: Belum ada perangkat IoT di platform."
            lines = [
                f"- ID: {d.id} | Nama: {d.name} | Serial: {d.serial} | Model: {d.model} | "
                f"User ID: {d.user_id} | Fitur: {d.feature}"
                for d in devices
            ]
            return "SEMUA PERANGKAT IOT PLATFORM:\n" + "\n".join(lines)

        @tool("tool_admin_list_features")
        async def admin_list_features() -> str:
            """[Admin] Melihat katalog fitur perangkat IoT."""
            try:
                async with services_scope() as svc:
                    features = await svc.iot_service.get_all_feature()
            except AppError as exc:
                return f"GAGAL: {exc.message}"
            if not features:
                return "KOSONG: Belum ada fitur perangkat terdaftar."
            lines = [
                f"- ID: {f.id} | Nama: {f.name} | Deskripsi: {f.description}" for f in features
            ]
            return "FITUR PERANGKAT IOT:\n" + "\n".join(lines)

        @tool("tool_broadcast_notification", args_schema=BroadcastNotificationInput)
        async def broadcast_notification(
            topic: str,
            title: str,
            body: str,
            notif_type: str = "announcement",
            image_url: str | None = None,
        ) -> str:
            """[Admin] Mengajukan broadcast notifikasi FCM ke semua user (perlu persetujuan)."""
            summary = (
                f"[Admin] Broadcast notifikasi '{title}' ke topik '{topic}' untuk semua pengguna"
            )
            return await _propose(
                "tool_broadcast_notification",
                summary,
                {
                    "topic": topic,
                    "title": title,
                    "body": body,
                    "notif_type": notif_type,
                    "image_url": image_url,
                },
            )

        tools.extend(
            [
                admin_list_users,
                admin_create_user,
                admin_delete_user,
                admin_reset_user_password,
                admin_list_all_devices,
                admin_list_features,
                broadcast_notification,
            ]
        )

    return tools
