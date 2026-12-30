import hmac
from collections.abc import Awaitable
from typing import cast

from redis.asyncio import Redis

from app.domain.otp import OtpConsumeResult

_CONSUME_OTP_LUA = """
local current = redis.call('GET', KEYS[1])
if not current then
    return 'expired'
end
if current ~= ARGV[1] then
    return 'invalid'
end
redis.call('DEL', KEYS[1])
return 'ok'
"""

_RATE_LIMIT_LUA = """
local count = redis.call('INCR', KEYS[1])
if count == 1 then
    redis.call('EXPIRE', KEYS[1], tonumber(ARGV[1]))
end
return count
"""


class RedisOtpStore:
    """Redis-backed OTP storage and rate limiting."""

    def __init__(self, redis_client: Redis) -> None:
        self._redis = redis_client

    async def check_and_increment_rate_limit(
        self,
        key: str,
        *,
        max_attempts: int,
        window_seconds: int,
    ) -> bool:
        raw_count = await cast(
            Awaitable[int],
            self._redis.eval(_RATE_LIMIT_LUA, 1, key, str(window_seconds)),
        )
        return int(raw_count) <= max_attempts

    async def store_otp(self, key: str, otp: str, *, ttl_seconds: int) -> None:
        await self._redis.set(key, otp, ex=ttl_seconds)

    async def verify_otp(self, key: str, otp: str) -> bool:
        stored = await self._redis.get(key)
        if stored is None:
            return False
        stored_str = stored.decode("utf-8") if isinstance(stored, bytes) else str(stored)
        return hmac.compare_digest(stored_str, otp)

    async def consume_otp(self, key: str, otp: str) -> OtpConsumeResult:
        raw_result = await cast(
            Awaitable[bytes | str],
            self._redis.eval(_CONSUME_OTP_LUA, 1, key, otp),
        )
        result = raw_result.decode("utf-8") if isinstance(raw_result, bytes) else str(raw_result)
        if result == "ok":
            return "ok"
        if result == "invalid":
            return "invalid"
        return "expired"
