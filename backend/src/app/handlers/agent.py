import asyncio
import logging
from collections.abc import AsyncIterator
from typing import Annotated, Any

from fastapi import Depends, Header, Query, Request, status
from fastapi.responses import JSONResponse, StreamingResponse

from app.config import Settings
from app.dependencies import (
    get_agent_chat_service,
    get_agent_event_bus,
    get_app_settings,
    get_current_user,
    get_current_user_stream,
)
from app.domain.agent import (
    AgentChatServiceProtocol,
    AgentEvent,
    AgentEventBusProtocol,
)
from app.models.agent import (
    ApprovalDecisionRequest,
    ChatAcceptedData,
    ChatHistoryData,
    ChatRequest,
    HistoryClearedData,
    PendingApprovalsData,
    StreamConnectedData,
    StreamEventData,
)
from app.models.auth import AuthenticatedUser
from app.models.common import WebResponse
from app.models.enums import ResponseCode
from app.utils.response import build_response, utc_timestamp
from app.utils.sse import SSE_HEADERS, SSE_KEEPALIVE, SSE_RETRY, format_sse

logger = logging.getLogger(__name__)


def _sse_envelope_json(
    *,
    path: str,
    status_code: int = status.HTTP_200_OK,
    code: ResponseCode | None = ResponseCode.SUCCESS,
    message: str = "Success",
    data: Any = None,
    errors: dict[str, object] | list[object] | str | None = None,
    success: bool | None = None,
) -> str:
    is_success = (200 <= status_code < 400) if success is None else success
    envelope = WebResponse[Any](
        success=is_success,
        status=status_code,
        code=code,
        message=message,
        path=path,
        timestamp=utc_timestamp(),
        errors=errors,
        meta=None,
        data=data,
    )
    return envelope.model_dump_json()


async def send_chat_handler(
    request: Request,
    payload: ChatRequest,
    current_user: Annotated[AuthenticatedUser, Depends(get_current_user)],
    chat_service: Annotated[AgentChatServiceProtocol, Depends(get_agent_chat_service)],
) -> JSONResponse:
    """Submit a user message to Sera and start background ReAct processing."""
    submission = await chat_service.submit_message(current_user, payload.message)
    return build_response(
        request,
        status_code=status.HTTP_202_ACCEPTED,
        code=ResponseCode.SUCCESS,
        message="Chat processing initiated",
        data=ChatAcceptedData(
            message_id=submission.message_id,
            user_id=submission.user_id,
            status="processing",
        ),
    )


async def stream_chat_response_handler(
    request: Request,
    current_user: Annotated[AuthenticatedUser, Depends(get_current_user_stream)],
    event_bus: Annotated[AgentEventBusProtocol, Depends(get_agent_event_bus)],
    settings: Annotated[Settings, Depends(get_app_settings)],
    message_id: Annotated[
        str | None,
        Query(max_length=64, description="Replay event milik `message_id` ini."),
    ] = None,
    last_event_id: Annotated[
        int | None,
        Query(ge=0, description="Alternatif query parameter untuk header `Last-Event-ID`."),
    ] = None,
    last_event_id_header: Annotated[str | None, Header(alias="Last-Event-ID")] = None,
) -> StreamingResponse:
    """Stream real-time Sera agent events over Server-Sent Events (SSE)."""
    user_id = str(current_user.user_id)
    path = request.url.path

    resume_from = last_event_id
    if resume_from is None and last_event_id_header and last_event_id_header.isdigit():
        resume_from = int(last_event_id_header)

    def wrap_event(event: AgentEvent) -> str:
        data = StreamEventData(
            message_id=event.message_id,
            user_id=event.user_id,
            seq=event.seq,
            type=event.type.value,
            content=event.content,
            metadata=event.metadata,
            created_at=event.created_at,
        )
        body = _sse_envelope_json(
            path=path,
            message=f"Agent event: {event.type.value}",
            data=data,
        )
        return format_sse(data=body, event=event.type.value, event_id=event.seq)

    async def event_stream() -> AsyncIterator[str]:
        yield SSE_RETRY
        connected_body = _sse_envelope_json(
            path=path,
            message="Stream connected",
            data=StreamConnectedData(user_id=user_id, message_id=message_id),
        )
        yield format_sse(data=connected_body, event="connected")
        try:
            async for event in event_bus.subscribe(
                user_id,
                last_event_id=resume_from,
                message_id=message_id,
                heartbeat_seconds=settings.agent_sse_heartbeat_seconds,
            ):
                if event is None:
                    if await request.is_disconnected():
                        break
                    yield SSE_KEEPALIVE
                    continue
                yield wrap_event(event)
        except asyncio.CancelledError:
            raise
        except Exception:
            logger.exception("Agent SSE stream failed user=%s", user_id)
            failure_body = _sse_envelope_json(
                path=path,
                status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
                code=ResponseCode.STREAM_ERROR,
                message="Koneksi stream terputus",
                data=None,
                success=False,
            )
            yield format_sse(data=failure_body, event="error")

    return StreamingResponse(
        event_stream(),
        media_type="text/event-stream",
        headers=SSE_HEADERS,
    )


async def get_chat_history_handler(
    request: Request,
    current_user: Annotated[AuthenticatedUser, Depends(get_current_user)],
    chat_service: Annotated[AgentChatServiceProtocol, Depends(get_agent_chat_service)],
) -> JSONResponse:
    """Retrieve stored conversation history for the authenticated user."""
    user_id = str(current_user.user_id)
    messages = await chat_service.get_history(user_id)
    return build_response(
        request,
        status_code=status.HTTP_200_OK,
        code=ResponseCode.SUCCESS,
        message="Chat history retrieved",
        data=ChatHistoryData(user_id=user_id, messages=messages),
    )


async def clear_chat_history_handler(
    request: Request,
    current_user: Annotated[AuthenticatedUser, Depends(get_current_user)],
    chat_service: Annotated[AgentChatServiceProtocol, Depends(get_agent_chat_service)],
) -> JSONResponse:
    """Clear stored conversation history and pending approvals for the authenticated user."""
    user_id = str(current_user.user_id)
    await chat_service.clear_history(user_id)
    return build_response(
        request,
        status_code=status.HTTP_200_OK,
        code=ResponseCode.SUCCESS,
        message="Chat history cleared",
        data=HistoryClearedData(user_id=user_id),
    )


async def list_pending_approvals_handler(
    request: Request,
    current_user: Annotated[AuthenticatedUser, Depends(get_current_user)],
    chat_service: Annotated[AgentChatServiceProtocol, Depends(get_agent_chat_service)],
) -> JSONResponse:
    """List active human-in-the-loop approval requests awaiting user confirmation."""
    user_id = str(current_user.user_id)
    approvals = await chat_service.list_pending_approvals(user_id)
    return build_response(
        request,
        status_code=status.HTTP_200_OK,
        code=ResponseCode.SUCCESS,
        message="Pending approvals retrieved",
        data=PendingApprovalsData(user_id=user_id, approvals=approvals),
    )


async def resolve_approval_handler(
    request: Request,
    approval_id: str,
    payload: ApprovalDecisionRequest,
    current_user: Annotated[AuthenticatedUser, Depends(get_current_user)],
    chat_service: Annotated[AgentChatServiceProtocol, Depends(get_agent_chat_service)],
) -> JSONResponse:
    """Approve or reject a pending HITL action proposed by Sera."""
    resolution = await chat_service.resolve_approval(current_user, approval_id, payload)
    msg = (
        "Aksi disetujui dan dieksekusi"
        if resolution.status == "approved"
        else "Aksi ditolak dan dibatalkan"
    )
    return build_response(
        request,
        status_code=status.HTTP_200_OK,
        code=ResponseCode.SUCCESS,
        message=msg,
        data=resolution,
    )
