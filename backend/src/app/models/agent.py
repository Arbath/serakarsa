from typing import Any, Literal

from pydantic import BaseModel, ConfigDict, Field


class ChatRequest(BaseModel):
    """Request payload for submitting a chat message to Sera."""

    model_config = ConfigDict(str_strip_whitespace=True)

    message: str = Field(
        ...,
        min_length=1,
        max_length=4000,
        description="Pesan pengguna untuk AI Agent Sera.",
        examples=["Cek kondisi sensor greenhouse saya sekarang"],
    )


class ChatAcceptedData(BaseModel):
    """Immediate response returned when a chat message is accepted for background processing."""

    message_id: str
    user_id: str
    status: Literal["processing"] = "processing"


class StreamConnectedData(BaseModel):
    """Initial SSE `connected` event payload."""

    user_id: str
    message_id: str | None = None


class StreamEventData(BaseModel):
    """Payload wrapped inside `WebResponse.data` for every SSE event."""

    message_id: str
    user_id: str
    seq: int
    type: Literal[
        "start",
        "token",
        "tool_call",
        "tool_result",
        "approval_required",
        "approval_resolved",
        "done",
        "error",
    ]
    content: str | None = None
    metadata: dict[str, Any] | None = None
    created_at: str


class ChatHistoryItem(BaseModel):
    """Single conversation turn stored in Redis history."""

    role: Literal["user", "assistant"]
    content: str
    created_at: str


class ChatHistoryData(BaseModel):
    """Conversation history returned for the authenticated user."""

    user_id: str
    messages: list[ChatHistoryItem]


class HistoryClearedData(BaseModel):
    """Confirmation returned after clearing a user's chat history."""

    user_id: str
    cleared: bool = True


class PendingApprovalItem(BaseModel):
    """Action proposed by Sera that is awaiting explicit human confirmation."""

    approval_id: str
    user_id: str
    message_id: str
    tool_name: str
    summary: str
    args: dict[str, Any]
    created_at: str
    expires_at: str


class PendingApprovalsData(BaseModel):
    """List of active pending human-in-the-loop approvals for the current user."""

    user_id: str
    approvals: list[PendingApprovalItem]


class ApprovalDecisionRequest(BaseModel):
    """Payload for approving or rejecting a pending HITL agent action."""

    approved: bool = Field(
        ...,
        description="Set `true` untuk mengeksekusi aksi, atau `false` untuk membatalkan.",
    )
    reason: str | None = Field(
        default=None,
        max_length=500,
        description="Alasan opsional saat menyetujui atau menolak aksi.",
    )


class ApprovalResolutionData(BaseModel):
    """Result returned after resolving a pending HITL action."""

    approval_id: str
    tool_name: str
    summary: str
    status: Literal["approved", "rejected"]
    result: str
    resolved_at: str
