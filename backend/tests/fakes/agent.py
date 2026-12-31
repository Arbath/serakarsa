import asyncio
import contextlib
from collections import defaultdict
from collections.abc import AsyncIterator, Sequence
from typing import Any

from langchain_core.messages import AIMessageChunk

from app.domain.agent import (
    AgentEvent,
    ChatMessage,
    PendingApprovalRecord,
)


class FakeChatHistoryRepository:
    """In-memory fake implementing ChatHistoryRepositoryProtocol."""

    def __init__(self, *, max_messages: int = 40) -> None:
        self._max = max_messages
        self._store: dict[str, list[ChatMessage]] = defaultdict(list)

    async def get_messages(self, user_id: str) -> list[ChatMessage]:
        items = list(self._store.get(user_id, []))[-self._max :]
        while items and items[0].role != "user":
            items.pop(0)
        return items

    async def append(self, user_id: str, messages: Sequence[ChatMessage]) -> None:
        buf = self._store[user_id]
        buf.extend(messages)
        if len(buf) > self._max:
            del buf[: len(buf) - self._max]

    async def clear(self, user_id: str) -> None:
        self._store.pop(user_id, None)


class FakeAgentRunLock:
    """In-memory fake implementing AgentRunLockProtocol."""

    def __init__(self) -> None:
        self._locks: dict[str, str] = {}

    async def acquire(self, user_id: str, token: str, ttl_seconds: int) -> bool:
        _ = ttl_seconds
        if user_id in self._locks:
            return False
        self._locks[user_id] = token
        return True

    async def release(self, user_id: str, token: str) -> None:
        if self._locks.get(user_id) == token:
            self._locks.pop(user_id, None)


class FakeAgentEventBus:
    """In-memory fake implementing AgentEventBusProtocol with replay & pub/sub."""

    def __init__(self) -> None:
        self._seq: dict[str, int] = defaultdict(int)
        self._backlog: dict[str, list[AgentEvent]] = defaultdict(list)
        self._all_events: dict[str, list[AgentEvent]] = defaultdict(list)
        self._subscribers: dict[str, set[asyncio.Queue[AgentEvent]]] = defaultdict(set)

    def published_events(self, user_id: str) -> list[AgentEvent]:
        return list(self._all_events.get(user_id, []))

    async def begin_run(self, user_id: str) -> None:
        self._backlog[user_id] = []

    async def publish(self, event: AgentEvent) -> AgentEvent:
        self._seq[event.user_id] += 1
        event.seq = self._seq[event.user_id]
        self._backlog[event.user_id].append(event)
        self._all_events[event.user_id].append(event)
        for queue in list(self._subscribers.get(event.user_id, ())):
            with contextlib.suppress(asyncio.QueueFull):
                queue.put_nowait(event)
        return event

    async def subscribe(
        self,
        user_id: str,
        *,
        last_event_id: int | None = None,
        message_id: str | None = None,
        heartbeat_seconds: float = 15.0,
    ) -> AsyncIterator[AgentEvent | None]:
        queue: asyncio.Queue[AgentEvent] = asyncio.Queue()
        self._subscribers[user_id].add(queue)
        try:
            backlog = list(self._backlog.get(user_id, []))
            high_water = max([e.seq for e in backlog] + [last_event_id or 0])

            replay: list[AgentEvent]
            if last_event_id is not None:
                replay = [e for e in backlog if e.seq > last_event_id]
            elif message_id:
                replay = [e for e in backlog if e.message_id == message_id]
            elif backlog and not backlog[-1].is_terminal:
                replay = backlog
            else:
                replay = []

            for event in replay:
                yield event

            while True:
                try:
                    event = await asyncio.wait_for(queue.get(), timeout=heartbeat_seconds)
                except TimeoutError:
                    yield None
                    continue
                if event.seq <= high_water:
                    continue
                high_water = event.seq
                yield event
        finally:
            self._subscribers[user_id].discard(queue)


class FakePendingApprovalStore:
    """In-memory fake implementing PendingApprovalStoreProtocol."""

    def __init__(self) -> None:
        self._items: dict[str, dict[str, PendingApprovalRecord]] = defaultdict(dict)

    async def save(self, record: PendingApprovalRecord, *, ttl_seconds: int) -> None:
        _ = ttl_seconds
        self._items[record.user_id][record.approval_id] = record

    async def get(self, user_id: str, approval_id: str) -> PendingApprovalRecord | None:
        return self._items.get(user_id, {}).get(approval_id)

    async def list_for_user(self, user_id: str) -> list[PendingApprovalRecord]:
        return sorted(self._items.get(user_id, {}).values(), key=lambda r: r.created_at)

    async def pop(self, user_id: str, approval_id: str) -> PendingApprovalRecord | None:
        return self._items.get(user_id, {}).pop(approval_id, None)

    async def clear_for_user(self, user_id: str) -> None:
        self._items.pop(user_id, None)


class FakeScriptedChatModel:
    """Deterministic fake LangChain chat model supporting `bind_tools` and `astream`."""

    def __init__(self, turns: list[list[AIMessageChunk]]) -> None:
        self._turns = list(turns)
        self.received_tool_names: list[str] = []
        self.invocations: list[list[Any]] = []

    def bind_tools(self, tools: Sequence[Any]) -> "FakeScriptedChatModel":
        self.received_tool_names = [t.name for t in tools]
        return self

    async def astream(self, messages: list[Any]) -> AsyncIterator[AIMessageChunk]:
        self.invocations.append(list(messages))
        if not self._turns:
            yield AIMessageChunk(content="Selesai.")
            return
        chunks = self._turns.pop(0)
        for chunk in chunks:
            yield chunk
