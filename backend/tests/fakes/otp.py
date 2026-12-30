import hmac

from app.domain.otp import OtpConsumeResult
from app.models.enums import EventOtp


class FakeOtpStore:
    """In-memory implementation of OtpStoreProtocol simulating Redis semantics."""

    def __init__(self) -> None:
        self.otps: dict[str, str] = {}
        self.rate_counts: dict[str, int] = {}

    async def check_and_increment_rate_limit(
        self,
        key: str,
        *,
        max_attempts: int,
        window_seconds: int,
    ) -> bool:
        _ = window_seconds
        count = self.rate_counts.get(key, 0) + 1
        self.rate_counts[key] = count
        return count <= max_attempts

    async def store_otp(self, key: str, otp: str, *, ttl_seconds: int) -> None:
        _ = ttl_seconds
        self.otps[key] = otp

    async def verify_otp(self, key: str, otp: str) -> bool:
        stored = self.otps.get(key)
        if stored is None:
            return False
        return hmac.compare_digest(stored, otp)

    async def consume_otp(self, key: str, otp: str) -> OtpConsumeResult:
        stored = self.otps.get(key)
        if stored is None:
            return "expired"
        if not hmac.compare_digest(stored, otp):
            return "invalid"
        del self.otps[key]
        return "ok"

    def expire_otp(self, key: str) -> None:
        """Test helper to simulate TTL expiration."""
        self.otps.pop(key, None)


class FakeOtpSender:
    """In-memory implementation of OtpSenderProtocol capturing dispatched OTPs."""

    def __init__(self) -> None:
        self.sent: list[tuple[str, str, EventOtp]] = []

    async def send_otp(self, email: str, otp: str, event: EventOtp) -> None:
        self.sent.append((email, otp, event))

    def last_otp_for(self, email: str) -> str | None:
        target = email.lower()
        for sent_email, otp, _ in reversed(self.sent):
            if sent_email.lower() == target:
                return otp
        return None
