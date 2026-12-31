import json
import logging
import time
from collections.abc import AsyncIterator, Sequence
from typing import Any

from redis.asyncio import Redis

from app.domain.agent import AgentEvent, ChatMessage, PendingApprovalRecord

logger = logging.getLogger(__name__)

_RELEASE_SCRIPT = """
if redis.call('get', KEYS[1]) == ARGV[1] then
    return redis.call('del', KEYS[1])
end
return 0
"""


def _decode_redis_str(value: Any) -> str:
    if isinstance(value, bytes | bytearray):
        return value.decode("utf-8", errors="replace")
    return str(value)


class AgentRedisKeys:
    """Centralized Redis key builder for Sera agent state."""

    def __init__(self, prefix: str = "agent") -> None:
        self._p = prefix

    def history(self, user_id: str) -> str:
        return f"{self._p}:history:{user_id}"

    def events(self, user_id: str) -> str:
        return f"{self._p}:events:{user_id}"

    def seq(self, user_id: str) -> str:
        return f"{self._p}:seq:{user_id}"

    def lock(self, user_id: str) -> str:
        return f"{self._p}:lock:{user_id}"

    def channel(self, user_id: str) -> str:
        return f"{self._p}:stream:{user_id}"

    def approval(self, user_id: str, approval_id: str) -> str:
        return f"{self._p}:approval:{user_id}:{approval_id}"

    def approval_index(self, user_id: str) -> str:
        return f"{self._p}:approvals:{user_id}"


class RedisChatHistoryRepository:
    """Redis LIST-backed chat history per user with sliding TTL."""

    def __init__(
        self,
        redis: Redis,
        keys: AgentRedisKeys,
        *,
        ttl_seconds: int,
        max_messages: int,
    ) -> None:
        self._redis = redis
        self._keys = keys
        self._ttl = ttl_seconds
        self._max = max_messages

    async def get_messages(self, user_id: str) -> list[ChatMessage]:
        raw_items: list[Any] = await self._redis.lrange(self._keys.history(user_id), -self._max, -1)
        messages = [m for m in (self._decode(r) for r in raw_items) if m is not None]
        while messages and messages[0].role != "user":
            messages.pop(0)
        return messages

    async def append(self, user_id: str, messages: Sequence[ChatMessage]) -> None:
        if not messages:
            return
        key = self._keys.history(user_id)
        payloads = [
            json.dumps(
                {"role": m.role, "content": m.content, "created_at": m.created_at},
                ensure_ascii=False,
            )
            for m in messages
        ]
        async with self._redis.pipeline(transaction=True) as pipe:
            pipe.rpush(key, *payloads)
            pipe.ltrim(key, -self._max, -1)
            pipe.expire(key, self._ttl)
            await pipe.execute()

    async def clear(self, user_id: str) -> None:
        await self._redis.delete(self._keys.history(user_id))

    @staticmethod
    def _decode(raw: Any) -> ChatMessage | None:
        try:
            data = json.loads(_decode_redis_str(raw))
            role = data.get("role")
            if role not in ("user", "assistant"):
                return None
            return ChatMessage(
                role=role,
                content=str(data["content"]),
                created_at=str(data.get("created_at", "")),
            )
        except (ValueError, KeyError, TypeError):
            logger.warning("Skipping malformed chat history entry")
            return None


class RedisAgentRunLock:
    """Distributed per-user lock ensuring only one active Sera run per user."""

    def __init__(self, redis: Redis, keys: AgentRedisKeys) -> None:
        self._redis = redis
        self._keys = keys

    async def acquire(self, user_id: str, token: str, ttl_seconds: int) -> bool:
        acquired = await self._redis.set(
            self._keys.lock(user_id),
            token,
            nx=True,
            ex=ttl_seconds,
        )
        return bool(acquired)

    async def release(self, user_id: str, token: str) -> None:
        await self._redis.eval(
            _RELEASE_SCRIPT,
            1,
            self._keys.lock(user_id),
            token,
        )


class RedisAgentEventBus:
    """Redis Pub/Sub event bus paired with a replay buffer for race-free SSE."""

    def __init__(
        self,
        redis: Redis,
        keys: AgentRedisKeys,
        *,
        replay_ttl_seconds: int,
        seq_ttl_seconds: int,
    ) -> None:
        self._redis = redis
        self._keys = keys
        self._replay_ttl = replay_ttl_seconds
        self._seq_ttl = seq_ttl_seconds

    async def begin_run(self, user_id: str) -> None:
        await self._redis.delete(self._keys.events(user_id))

    async def publish(self, event: AgentEvent) -> AgentEvent:
        seq_key = self._keys.seq(event.user_id)
        events_key = self._keys.events(event.user_id)
        event.seq = int(await self._redis.incr(seq_key))
        payload = json.dumps(event.to_dict(), ensure_ascii=False)
        async with self._redis.pipeline(transaction=True) as pipe:
            pipe.rpush(events_key, payload)
            pipe.expire(events_key, self._replay_ttl)
            pipe.expire(seq_key, self._seq_ttl)
            pipe.publish(self._keys.channel(event.user_id), payload)
            await pipe.execute()
        return event

    async def subscribe(
        self,
        user_id: str,
        *,
        last_event_id: int | None = None,
        message_id: str | None = None,
        heartbeat_seconds: float = 15.0,
    ) -> AsyncIterator[AgentEvent | None]:
        channel = self._keys.channel(user_id)
        pubsub = self._redis.pubsub(ignore_subscribe_messages=True)
        await pubsub.subscribe(channel)
        try:
            raw_backlog: list[Any] = await self._redis.lrange(self._keys.events(user_id), 0, -1)
            backlog = self._parse_backlog(raw_backlog)
            high_water = max([e.seq for e in backlog] + [last_event_id or 0])

            for event in self._select_replay(backlog, last_event_id, message_id):
                yield event

            last_yield = time.monotonic()
            while True:
                msg = await pubsub.get_message(timeout=1.0)
                if msg is None or msg.get("type") != "message":
                    if time.monotonic() - last_yield >= heartbeat_seconds:
                        last_yield = time.monotonic()
                        yield None
                    continue
                try:
                    event = AgentEvent.from_dict(json.loads(_decode_redis_str(msg["data"])))
                except (ValueError, KeyError, TypeError):
                    logger.warning("Skipping malformed agent pubsub message")
                    continue
                if event.seq <= high_water:
                    continue
                high_water = event.seq
                last_yield = time.monotonic()
                yield event
        finally:
            try:
                await pubsub.unsubscribe(channel)
                await pubsub.aclose()
            except Exception:
                logger.debug("Agent pubsub cleanup failed", exc_info=True)

    @staticmethod
    def _parse_backlog(raw_items: list[Any]) -> list[AgentEvent]:
        events: list[AgentEvent] = []
        for raw in raw_items:
            try:
                events.append(AgentEvent.from_dict(json.loads(_decode_redis_str(raw))))
            except (ValueError, KeyError, TypeError):
                continue
        return events

    @staticmethod
    def _select_replay(
        backlog: list[AgentEvent],
        last_event_id: int | None,
        message_id: str | None,
    ) -> list[AgentEvent]:
        if last_event_id is not None:
            return [e for e in backlog if e.seq > last_event_id]
        if message_id:
            return [e for e in backlog if e.message_id == message_id]
        if backlog and not backlog[-1].is_terminal:
            return backlog
        return []


class RedisPendingApprovalStore:
    """Redis-backed store for pending HITL approvals with per-item TTL."""

    def __init__(self, redis: Redis, keys: AgentRedisKeys) -> None:
        self._redis = redis
        self._keys = keys

    async def save(self, record: PendingApprovalRecord, *, ttl_seconds: int) -> None:
        item_key = self._keys.approval(record.user_id, record.approval_id)
        idx_key = self._keys.approval_index(record.user_id)
        payload = json.dumps(record.to_dict(), ensure_ascii=False)
        async with self._redis.pipeline(transaction=True) as pipe:
            pipe.set(item_key, payload, ex=ttl_seconds)
            pipe.sadd(idx_key, record.approval_id)
            pipe.expire(idx_key, max(ttl_seconds * 2, 3600))
            await pipe.execute()

    async def get(self, user_id: str, approval_id: str) -> PendingApprovalRecord | None:
        raw = await self._redis.get(self._keys.approval(user_id, approval_id))
        if raw is None:
            return None
        try:
            return PendingApprovalRecord.from_dict(json.loads(_decode_redis_str(raw)))
        except (ValueError, KeyError, TypeError):
            logger.warning("Skipping malformed pending approval entry %s", approval_id)
            return None

    async def list_for_user(self, user_id: str) -> list[PendingApprovalRecord]:
        idx_key = self._keys.approval_index(user_id)
        members: set[Any] = await self._redis.smembers(idx_key)
        if not members:
            return []
        approval_ids = [_decode_redis_str(member) for member in members]
        keys = [self._keys.approval(user_id, aid) for aid in approval_ids]
        raw_values: list[Any] = await self._redis.mget(keys)
        records: list[PendingApprovalRecord] = []
        stale_ids: list[str] = []
        for aid, raw in zip(approval_ids, raw_values, strict=True):
            if raw is None:
                stale_ids.append(aid)
                continue
            try:
                records.append(PendingApprovalRecord.from_dict(json.loads(_decode_redis_str(raw))))
            except (ValueError, KeyError, TypeError):
                stale_ids.append(aid)
        if stale_ids:
            await self._redis.srem(idx_key, *stale_ids)
        records.sort(key=lambda item: item.created_at)
        return records

    async def pop(self, user_id: str, approval_id: str) -> PendingApprovalRecord | None:
        item_key = self._keys.approval(user_id, approval_id)
        idx_key = self._keys.approval_index(user_id)
        raw = await self._redis.getdel(item_key)
        await self._redis.srem(idx_key, approval_id)
        if raw is None:
            return None
        try:
            return PendingApprovalRecord.from_dict(json.loads(_decode_redis_str(raw)))
        except (ValueError, KeyError, TypeError):
            return None

    async def clear_for_user(self, user_id: str) -> None:
        idx_key = self._keys.approval_index(user_id)
        members: set[Any] = await self._redis.smembers(idx_key)
        keys_to_delete = [idx_key]
        for member in members:
            keys_to_delete.append(self._keys.approval(user_id, _decode_redis_str(member)))
        await self._redis.delete(*keys_to_delete)
