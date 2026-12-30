import secrets
import time
from uuid import UUID


def generate_uuid7() -> UUID:
    """Generate an RFC 9562 time-ordered UUIDv7."""
    timestamp_ms = time.time_ns() // 1_000_000
    rand_a = secrets.randbits(12)
    rand_b = secrets.randbits(62)

    value = (timestamp_ms & 0xFFFFFFFFFFFF) << 80
    value |= 0x7 << 76
    value |= rand_a << 64
    value |= 0x2 << 62
    value |= rand_b
    return UUID(int=value)
