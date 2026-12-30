from datetime import datetime
from uuid import UUID

from pydantic import BaseModel, Field

from app.models.enums import AndroidPriority


class AndroidNotificationConfig(BaseModel):
    """Android-specific FCM notification options."""

    channel_id: str | None = None
    sound: str | None = None
    tag: str | None = None


class AndroidConfig(BaseModel):
    """Android-specific FCM delivery configuration."""

    priority: AndroidPriority
    ttl: str | None = Field(default=None, examples=["3600s"])
    notification: AndroidNotificationConfig | None = None


class FcmNotification(BaseModel):
    """Notification display content sent via FCM and persisted in-app."""

    type: str = Field(min_length=1, max_length=100, examples=["promo"])
    title: str = Field(min_length=1, max_length=255, examples=["Promo spesial"])
    body: str = Field(min_length=1, examples=["Dapatkan diskon 20% hari ini!"])
    image_url: str | None = None


class FcmMessage(BaseModel):
    """Request payload for creating or broadcasting an FCM notification."""

    type: str = Field(min_length=1, max_length=100, examples=["promo"])
    topic: str | None = None
    token: str | None = None
    notification: FcmNotification
    data: dict[str, str] | None = Field(
        default=None,
        description=(
            "Data tambahan untuk client. Field `type` selalu ditambahkan oleh server "
            "dengan nilai yang sama seperti `type` pada body."
        ),
        examples=[{"type": "promo", "screen": "promo-detail"}],
    )
    android: AndroidConfig | None = None


class Notification(BaseModel):
    """In-app and FCM push notification representation."""

    id: UUID
    user_id: UUID
    type: str = Field(
        description=(
            "Jenis notifikasi (juga dikirim pada `data.type` di FCM). "
            "Tipe sistem: `login_alert`, `password_reset`; tipe broadcast/custom: mis. `promo`."
        ),
        examples=["login_alert"],
    )
    title: str
    body: str
    image_url: str | None = None
    data: dict[str, str] | None = Field(
        default=None,
        description=(
            "Key-value string tambahan untuk routing/aksi di client. Selalu menyertakan `type`."
        ),
    )
    is_read: bool
    created_at: datetime
