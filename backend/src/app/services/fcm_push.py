import asyncio
import json
import logging
from datetime import timedelta
from pathlib import Path
from typing import Any

import firebase_admin
from firebase_admin import credentials, messaging

from app.config import Settings
from app.models.notification import AndroidConfig

logger = logging.getLogger(__name__)


def parse_fcm_ttl(ttl: str | None) -> timedelta | None:
    """Parse an FCM TTL duration string such as `'3600s'` into a `timedelta`."""
    if not ttl:
        return None
    raw = ttl.strip().lower()
    if raw.endswith("s"):
        raw = raw[:-1]
    try:
        seconds = float(raw)
    except ValueError:
        logger.warning("Ignoring invalid FCM TTL value: %r", ttl)
        return None
    if seconds <= 0:
        return None
    return timedelta(seconds=seconds)


def build_android_config(android: AndroidConfig | None) -> messaging.AndroidConfig | None:
    """Translate Pydantic AndroidConfig into Google FCM SDK AndroidConfig."""
    if android is None:
        return None
    android_notif = None
    if android.notification is not None:
        android_notif = messaging.AndroidNotification(
            channel_id=android.notification.channel_id,
            sound=android.notification.sound,
            tag=android.notification.tag,
        )
    return messaging.AndroidConfig(
        priority=android.priority.value,
        ttl=parse_fcm_ttl(android.ttl),
        notification=android_notif,
    )


def init_firebase_app(settings: Settings) -> firebase_admin.App | None:
    """Initialize a Firebase Admin app from configured service-account credentials."""
    cred: Any = None
    if settings.firebase_credentials_json.strip():
        cert_info = json.loads(settings.firebase_credentials_json)
        cred = credentials.Certificate(cert_info)
    elif settings.firebase_credentials_path.strip():
        cred_path = Path(settings.firebase_credentials_path).expanduser()
        if not cred_path.exists():
            logger.warning("Firebase credentials file not found at %s", cred_path)
            return None
        cred = credentials.Certificate(str(cred_path))
    else:
        return None

    try:
        return firebase_admin.get_app()
    except ValueError:
        return firebase_admin.initialize_app(cred)


class GoogleFcmPushService:
    """Push notification dispatcher backed by Google's `firebase-admin` FCM SDK."""

    def __init__(self, firebase_app: firebase_admin.App | None) -> None:
        self._firebase_app = firebase_app

    def _send_to_tokens_sync(
        self,
        *,
        tokens: list[str],
        title: str,
        body: str,
        image_url: str | None,
        data: dict[str, str] | None,
        android: AndroidConfig | None,
    ) -> int:
        if not tokens:
            return 0
        if self._firebase_app is None:
            logger.info(
                "Firebase credentials not configured; skipping FCM push to %d token(s) (%s)",
                len(tokens),
                title,
            )
            return 0

        notification = messaging.Notification(title=title, body=body, image=image_url)
        android_cfg = build_android_config(android)
        multicast = messaging.MulticastMessage(
            tokens=tokens,
            notification=notification,
            data=data,
            android=android_cfg,
        )
        batch_response = messaging.send_each_for_multicast(multicast, app=self._firebase_app)
        if batch_response.failure_count > 0:
            logger.warning(
                "FCM multicast partially failed: success=%d failure=%d",
                batch_response.success_count,
                batch_response.failure_count,
            )
        return int(batch_response.success_count)

    def _send_to_topic_sync(
        self,
        *,
        topic: str,
        title: str,
        body: str,
        image_url: str | None,
        data: dict[str, str] | None,
        android: AndroidConfig | None,
    ) -> str | None:
        if self._firebase_app is None:
            logger.info(
                "Firebase credentials not configured; skipping FCM topic broadcast to %r (%s)",
                topic,
                title,
            )
            return None

        message = messaging.Message(
            topic=topic,
            notification=messaging.Notification(title=title, body=body, image=image_url),
            data=data,
            android=build_android_config(android),
        )
        message_id: str = messaging.send(message, app=self._firebase_app)
        return message_id

    async def send_to_tokens(
        self,
        *,
        tokens: list[str],
        title: str,
        body: str,
        image_url: str | None = None,
        data: dict[str, str] | None = None,
        android: AndroidConfig | None = None,
    ) -> int:
        return await asyncio.to_thread(
            self._send_to_tokens_sync,
            tokens=tokens,
            title=title,
            body=body,
            image_url=image_url,
            data=data,
            android=android,
        )

    async def send_to_topic(
        self,
        *,
        topic: str,
        title: str,
        body: str,
        image_url: str | None = None,
        data: dict[str, str] | None = None,
        android: AndroidConfig | None = None,
    ) -> str | None:
        return await asyncio.to_thread(
            self._send_to_topic_sync,
            topic=topic,
            title=title,
            body=body,
            image_url=image_url,
            data=data,
            android=android,
        )
