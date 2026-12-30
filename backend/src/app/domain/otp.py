from typing import Literal, Protocol

from app.models.enums import EventOtp

OtpConsumeResult = Literal["ok", "invalid", "expired"]


class OtpStoreProtocol(Protocol):
    """Contract for OTP storage and rate limiting (backed by Redis)."""

    async def check_and_increment_rate_limit(
        self,
        key: str,
        *,
        max_attempts: int,
        window_seconds: int,
    ) -> bool: ...

    async def store_otp(self, key: str, otp: str, *, ttl_seconds: int) -> None: ...

    async def verify_otp(self, key: str, otp: str) -> bool: ...

    async def consume_otp(self, key: str, otp: str) -> OtpConsumeResult: ...


class OtpSenderProtocol(Protocol):
    """Contract for delivering OTP codes to a user."""

    async def send_otp(self, email: str, otp: str, event: EventOtp) -> None: ...
