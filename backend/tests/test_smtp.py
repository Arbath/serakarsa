import os
from email.message import EmailMessage
from typing import Any

import pytest

from app.config import Settings
from app.models.enums import EventOtp
from app.services.otp_sender import SmtpOtpSender
from app.utils.security import generate_otp_code


class _FakeSmtpConnection:
    def __init__(self, calls: list[tuple[str, Any]]) -> None:
        self._calls = calls

    def __enter__(self) -> "_FakeSmtpConnection":
        return self

    def __exit__(self, *args: object) -> None:
        return None

    def starttls(self, *, context: Any = None) -> None:
        self._calls.append(("starttls", context is not None))

    def login(self, user: str, password: str) -> None:
        self._calls.append(("login", user))

    def send_message(self, msg: EmailMessage) -> None:
        self._calls.append(("send_message", msg))


async def test_smtp_sender_uses_ssl_on_port_465(monkeypatch: pytest.MonkeyPatch) -> None:
    calls: list[tuple[str, Any]] = []

    def fake_smtp_ssl(
        host: str,
        port: int,
        *,
        timeout: int,
        context: Any,
    ) -> _FakeSmtpConnection:
        calls.append(("SMTP_SSL", (host, port, timeout, context is not None)))
        return _FakeSmtpConnection(calls)

    monkeypatch.setattr("smtplib.SMTP_SSL", fake_smtp_ssl)

    settings = Settings(
        smtp_host="smtp.example.com",
        smtp_port=465,
        smtp_username="sender@example.com",
        smtp_password="secret",
        smtp_from_email="sender@example.com",
        smtp_use_tls=True,
    )
    sender = SmtpOtpSender(settings=settings)

    await sender.send_otp("developer@teknohole.com", "123456", EventOtp.REGISTRATION_NEW_USER)

    assert calls[0] == ("SMTP_SSL", ("smtp.example.com", 465, 10, True))
    assert calls[1] == ("login", "sender@example.com")
    assert calls[2][0] == "send_message"

    msg: EmailMessage = calls[2][1]
    assert msg["To"] == "developer@teknohole.com"
    assert "Verifikasi Pendaftaran" in str(msg["Subject"])
    assert msg.is_multipart()

    plain_part = msg.get_body(preferencelist=("plain",))
    html_part = msg.get_body(preferencelist=("html",))
    assert plain_part is not None
    assert html_part is not None
    assert "123456" in plain_part.get_content()
    assert "123456" in html_part.get_content()
    assert "VERIFIKASI PENDAFTARAN" in html_part.get_content()


async def test_smtp_sender_uses_starttls_on_port_587(monkeypatch: pytest.MonkeyPatch) -> None:
    calls: list[tuple[str, Any]] = []

    def fake_smtp(host: str, port: int, *, timeout: int) -> _FakeSmtpConnection:
        calls.append(("SMTP", (host, port, timeout)))
        return _FakeSmtpConnection(calls)

    monkeypatch.setattr("smtplib.SMTP", fake_smtp)

    settings = Settings(
        smtp_host="smtp.example.com",
        smtp_port=587,
        smtp_username="sender@example.com",
        smtp_password="secret",
        smtp_from_email="sender@example.com",
        smtp_use_tls=True,
    )
    sender = SmtpOtpSender(settings=settings)

    await sender.send_otp("developer@teknohole.com", "654321", EventOtp.RESET_PASSWORD)

    assert calls[0] == ("SMTP", ("smtp.example.com", 587, 10))
    assert calls[1] == ("starttls", True)
    assert calls[2] == ("login", "sender@example.com")
    assert calls[3][0] == "send_message"

    msg: EmailMessage = calls[3][1]
    assert "Reset Password" in str(msg["Subject"])
    html_part = msg.get_body(preferencelist=("html",))
    assert html_part is not None
    assert "654321" in html_part.get_content()
    assert "RESET PASSWORD" in html_part.get_content()


@pytest.mark.smtp
async def test_send_email_via_env_smtp() -> None:
    """Send a real test OTP email using SMTP settings from .env."""
    settings = Settings()
    if not settings.smtp_host:
        pytest.skip("SMTP_HOST is not configured in .env")

    recipient = os.getenv("SMTP_TEST_TO", "teknohole@gmail.com")
    otp = generate_otp_code()
    sender = SmtpOtpSender(settings=settings)

    await sender.send_otp(recipient, otp, EventOtp.REGISTRATION_NEW_USER)
