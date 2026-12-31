from collections.abc import AsyncIterator, Sequence
from dataclasses import dataclass, field
from enum import StrEnum
from typing import Any, Literal, Protocol, Self

from app.models.agent import (
    ApprovalDecisionRequest,
    ApprovalResolutionData,
    ChatHistoryItem,
    PendingApprovalItem,
)
from app.models.auth import AuthenticatedUser
from app.utils.response import utc_timestamp


class EventType(StrEnum):
    """Lifecycle event types streamed over the Agent SSE channel."""

    START = "start"
    TOKEN = "token"
    TOOL_CALL = "tool_call"
    TOOL_RESULT = "tool_result"
    APPROVAL_REQUIRED = "approval_required"
    APPROVAL_RESOLVED = "approval_resolved"
    DONE = "done"
    ERROR = "error"


TERMINAL_EVENTS = frozenset({EventType.DONE, EventType.ERROR})


@dataclass(frozen=True, slots=True)
class ChatMessage:
    """Persisted user or assistant turn in conversation history."""

    role: Literal["user", "assistant"]
    content: str
    created_at: str = field(default_factory=utc_timestamp)


@dataclass(frozen=True, slots=True)
class ChatSubmission:
    """Handle returned once an agent run has been scheduled."""

    message_id: str
    user_id: str
    status: str = "processing"


@dataclass(frozen=True, slots=True)
class AgentStreamItem:
    """Raw item yielded by the ReAct agent runner before sequence numbering."""

    type: EventType
    content: str | None = None
    metadata: dict[str, Any] | None = None


@dataclass(slots=True)
class AgentEvent:
    """Sequenced event published to Redis Pub/Sub and replay buffer."""

    type: EventType
    message_id: str
    user_id: str
    content: str | None = None
    metadata: dict[str, Any] | None = None
    seq: int = 0
    created_at: str = field(default_factory=utc_timestamp)

    @property
    def is_terminal(self) -> bool:
        return self.type in TERMINAL_EVENTS

    def to_dict(self) -> dict[str, Any]:
        return {
            "type": self.type.value,
            "message_id": self.message_id,
            "user_id": self.user_id,
            "content": self.content,
            "metadata": self.metadata,
            "seq": self.seq,
            "created_at": self.created_at,
        }

    @classmethod
    def from_dict(cls, data: dict[str, Any]) -> Self:
        return cls(
            type=EventType(data["type"]),
            message_id=str(data["message_id"]),
            user_id=str(data["user_id"]),
            content=data.get("content"),
            metadata=data.get("metadata"),
            seq=int(data.get("seq", 0)),
            created_at=str(data.get("created_at") or utc_timestamp()),
        )


@dataclass(frozen=True, slots=True)
class PendingApprovalRecord:
    """Pending HITL mutation proposed by Sera, stored in Redis until resolved or expired."""

    approval_id: str
    user_id: str
    message_id: str
    tool_name: str
    summary: str
    args: dict[str, Any]
    created_at: str
    expires_at: str

    def to_dict(self) -> dict[str, Any]:
        return {
            "approval_id": self.approval_id,
            "user_id": self.user_id,
            "message_id": self.message_id,
            "tool_name": self.tool_name,
            "summary": self.summary,
            "args": self.args,
            "created_at": self.created_at,
            "expires_at": self.expires_at,
        }

    @classmethod
    def from_dict(cls, data: dict[str, Any]) -> Self:
        return cls(
            approval_id=str(data["approval_id"]),
            user_id=str(data["user_id"]),
            message_id=str(data["message_id"]),
            tool_name=str(data["tool_name"]),
            summary=str(data["summary"]),
            args=dict(data.get("args") or {}),
            created_at=str(data["created_at"]),
            expires_at=str(data["expires_at"]),
        )


class ChatHistoryRepositoryProtocol(Protocol):
    """Persistence contract for per-user agent conversation history."""

    async def get_messages(self, user_id: str) -> list[ChatMessage]: ...

    async def append(self, user_id: str, messages: Sequence[ChatMessage]) -> None: ...

    async def clear(self, user_id: str) -> None: ...


class AgentEventBusProtocol(Protocol):
    """Contract for SSE event distribution with replay support."""

    async def begin_run(self, user_id: str) -> None: ...

    async def publish(self, event: AgentEvent) -> AgentEvent: ...

    def subscribe(
        self,
        user_id: str,
        *,
        last_event_id: int | None = None,
        message_id: str | None = None,
        heartbeat_seconds: float = 15.0,
    ) -> AsyncIterator[AgentEvent | None]: ...


class AgentRunLockProtocol(Protocol):
    """Contract preventing concurrent agent runs for the same user."""

    async def acquire(self, user_id: str, token: str, ttl_seconds: int) -> bool: ...

    async def release(self, user_id: str, token: str) -> None: ...


class PendingApprovalStoreProtocol(Protocol):
    """Contract for storing and consuming pending HITL approval requests."""

    async def save(self, record: PendingApprovalRecord, *, ttl_seconds: int) -> None: ...

    async def get(self, user_id: str, approval_id: str) -> PendingApprovalRecord | None: ...

    async def list_for_user(self, user_id: str) -> list[PendingApprovalRecord]: ...

    async def pop(self, user_id: str, approval_id: str) -> PendingApprovalRecord | None: ...

    async def clear_for_user(self, user_id: str) -> None: ...


class AgentActionExecutorProtocol(Protocol):
    """Contract for executing a previously approved mutation tool natively."""

    async def execute(
        self,
        actor: AuthenticatedUser,
        tool_name: str,
        args: dict[str, Any],
    ) -> str: ...


class AgentRunnerProtocol(Protocol):
    """Contract for streaming ReAct steps from the LLM and tools."""

    def stream(
        self,
        *,
        actor: AuthenticatedUser,
        message_id: str,
        message: str,
        history: Sequence[ChatMessage],
    ) -> AsyncIterator[AgentStreamItem]: ...


class AgentChatServiceProtocol(Protocol):
    """Contract for managing Sera chat runs, history, and HITL approvals."""

    async def submit_message(self, actor: AuthenticatedUser, text: str) -> ChatSubmission: ...

    async def get_history(self, user_id: str) -> list[ChatHistoryItem]: ...

    async def clear_history(self, user_id: str) -> None: ...

    async def list_pending_approvals(self, user_id: str) -> list[PendingApprovalItem]: ...

    async def resolve_approval(
        self,
        actor: AuthenticatedUser,
        approval_id: str,
        decision: ApprovalDecisionRequest,
    ) -> ApprovalResolutionData: ...

    async def shutdown(self, grace_seconds: float = 10.0) -> None: ...
