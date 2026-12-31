from typing import Any

from fastapi import APIRouter, status

from app.handlers.agent import (
    clear_chat_history_handler,
    get_chat_history_handler,
    list_pending_approvals_handler,
    resolve_approval_handler,
    send_chat_handler,
    stream_chat_response_handler,
)
from app.models.agent import (
    ApprovalResolutionData,
    ChatAcceptedData,
    ChatHistoryData,
    HistoryClearedData,
    PendingApprovalsData,
)
from app.models.common import WebResponse

router = APIRouter(prefix="/api/agent/chat", tags=["Agent"])

_ERROR_MODEL = WebResponse[None]


def _err(description: str) -> dict[str, Any]:
    return {"model": _ERROR_MODEL, "description": description}


router.add_api_route(
    "",
    send_chat_handler,
    methods=["POST"],
    status_code=status.HTTP_202_ACCEPTED,
    response_model=WebResponse[ChatAcceptedData],
    summary="Send a chat message to Sera AI Agent",
    description=(
        "Accepts a user message, acquires a per-user Redis lock, and starts Sera's ReAct loop "
        "in the background. Stream real-time events via `GET /api/agent/chat/response`."
    ),
    responses={
        202: {"model": WebResponse[ChatAcceptedData], "description": "Chat processing initiated"},
        401: _err("Missing, invalid, or expired Bearer token"),
        409: _err("A previous chat message is still being processed (`CHAT_IN_PROGRESS`)"),
        422: _err("Request body failed schema validation"),
    },
)
router.add_api_route(
    "/response",
    stream_chat_response_handler,
    methods=["GET"],
    summary="Stream Sera AI Agent events over Server-Sent Events (SSE)",
    description=(
        "Subscribes to the authenticated user's Redis Pub/Sub + replay buffer channel. "
        "Emits `connected`, `start`, `token`, `tool_call`, `tool_result`, `approval_required`, "
        "`approval_resolved`, `done`, and `error` events wrapped in the standard `WebResponse` "
        "envelope. Supports `Authorization: Bearer <jwt>` or `?token=<jwt>`, as well as "
        "`Last-Event-ID` / `?last_event_id=` and `?message_id=` replay."
    ),
    responses={
        200: {
            "description": "SSE event stream",
            "content": {"text/event-stream": {"schema": {"type": "string"}}},
        },
        401: _err("Missing, invalid, or expired Bearer token"),
    },
)
router.add_api_route(
    "/history",
    get_chat_history_handler,
    methods=["GET"],
    response_model=WebResponse[ChatHistoryData],
    summary="Get the authenticated user's chat history with Sera",
    responses={
        200: {"model": WebResponse[ChatHistoryData], "description": "Chat history retrieved"},
        401: _err("Missing, invalid, or expired Bearer token"),
    },
)
router.add_api_route(
    "",
    clear_chat_history_handler,
    methods=["DELETE"],
    response_model=WebResponse[HistoryClearedData],
    summary="Clear the authenticated user's chat history and pending approvals",
    responses={
        200: {"model": WebResponse[HistoryClearedData], "description": "Chat history cleared"},
        401: _err("Missing, invalid, or expired Bearer token"),
    },
)
router.add_api_route(
    "/approvals",
    list_pending_approvals_handler,
    methods=["GET"],
    response_model=WebResponse[PendingApprovalsData],
    summary="List pending Human-in-the-Loop approvals proposed by Sera",
    description=(
        "Returns active mutation actions (relay control, schedules, profile/password updates, "
        "notifications, etc.) awaiting explicit user confirmation."
    ),
    responses={
        200: {"model": WebResponse[PendingApprovalsData], "description": "Pending approvals"},
        401: _err("Missing, invalid, or expired Bearer token"),
    },
)
router.add_api_route(
    "/approval/{approval_id}",
    resolve_approval_handler,
    methods=["POST"],
    response_model=WebResponse[ApprovalResolutionData],
    summary="Approve or reject a pending Sera HITL action",
    description=(
        "When `approved=true`, executes the pending action natively against FastAPI services "
        "using the authenticated user's permissions and publishes `approval_resolved` on SSE. "
        "When `approved=false`, cancels the pending action."
    ),
    responses={
        200: {"model": WebResponse[ApprovalResolutionData], "description": "Approval resolved"},
        401: _err("Missing, invalid, or expired Bearer token"),
        404: _err("Pending approval not found or expired"),
        422: _err("Request body failed schema validation"),
    },
)
