import asyncio
import logging
import uuid
from typing import Literal

from app.config import Settings
from app.domain.agent import (
    AgentActionExecutorProtocol,
    AgentEvent,
    AgentEventBusProtocol,
    AgentRunLockProtocol,
    AgentRunnerProtocol,
    ChatHistoryRepositoryProtocol,
    ChatMessage,
    ChatSubmission,
    EventType,
    PendingApprovalStoreProtocol,
)
from app.domain.exceptions import ConflictError, NotFoundError
from app.models.agent import (
    ApprovalDecisionRequest,
    ApprovalResolutionData,
    ChatHistoryItem,
    PendingApprovalItem,
)
from app.models.auth import AuthenticatedUser
from app.models.enums import ResponseCode
from app.services.agent_tools import redact_approval_args
from app.utils.response import utc_timestamp

logger = logging.getLogger(__name__)


class AgentChatService:
    """Orchestrates Sera chat runs, Redis history/locks, SSE streaming, and HITL approvals."""

    def __init__(
        self,
        *,
        history: ChatHistoryRepositoryProtocol,
        events: AgentEventBusProtocol,
        locks: AgentRunLockProtocol,
        approvals: PendingApprovalStoreProtocol,
        executor: AgentActionExecutorProtocol,
        runner: AgentRunnerProtocol,
        settings: Settings,
    ) -> None:
        self._history = history
        self._events = events
        self._locks = locks
        self._approvals = approvals
        self._executor = executor
        self._runner = runner
        self._settings = settings
        self._tasks: set[asyncio.Task[None]] = set()

    async def submit_message(self, actor: AuthenticatedUser, text: str) -> ChatSubmission:
        user_id = str(actor.user_id)
        message_id = uuid.uuid4().hex
        acquired = await self._locks.acquire(
            user_id, message_id, self._settings.agent_run_lock_ttl_seconds
        )
        if not acquired:
            raise ConflictError(
                "Pesan sebelumnya masih diproses. Tunggu hingga selesai.",
                code=ResponseCode.CHAT_IN_PROGRESS,
            )

        try:
            history = await self._history.get_messages(user_id)
            await self._events.begin_run(user_id)
            await self._events.publish(
                AgentEvent(type=EventType.START, message_id=message_id, user_id=user_id)
            )
        except BaseException:
            await self._release(user_id, message_id)
            raise

        task = asyncio.create_task(
            self._execute(actor, message_id, text, history),
            name=f"sera-run-{message_id}",
        )
        self._tasks.add(task)
        task.add_done_callback(self._tasks.discard)
        return ChatSubmission(message_id=message_id, user_id=user_id)

    async def get_history(self, user_id: str) -> list[ChatHistoryItem]:
        messages = await self._history.get_messages(user_id)
        return [
            ChatHistoryItem(role=m.role, content=m.content, created_at=m.created_at)
            for m in messages
        ]

    async def clear_history(self, user_id: str) -> None:
        await self._history.clear(user_id)
        await self._approvals.clear_for_user(user_id)

    async def list_pending_approvals(self, user_id: str) -> list[PendingApprovalItem]:
        records = await self._approvals.list_for_user(user_id)
        return [
            PendingApprovalItem(
                approval_id=item.approval_id,
                user_id=item.user_id,
                message_id=item.message_id,
                tool_name=item.tool_name,
                summary=item.summary,
                args=redact_approval_args(item.args),
                created_at=item.created_at,
                expires_at=item.expires_at,
            )
            for item in records
        ]

    async def resolve_approval(
        self,
        actor: AuthenticatedUser,
        approval_id: str,
        decision: ApprovalDecisionRequest,
    ) -> ApprovalResolutionData:
        user_id = str(actor.user_id)
        record = await self._approvals.pop(user_id, approval_id)
        if record is None:
            raise NotFoundError("Permintaan persetujuan tidak ditemukan atau sudah kedaluwarsa")

        resolved_at = utc_timestamp()
        status_label: Literal["approved", "rejected"]
        if decision.approved:
            status_label = "approved"
            result_text = await self._executor.execute(actor, record.tool_name, record.args)
        else:
            status_label = "rejected"
            result_text = f"Aksi '{record.summary}' dibatalkan oleh pengguna."
            if decision.reason:
                result_text = f"{result_text} Alasan: {decision.reason}"

        await self._events.publish(
            AgentEvent(
                type=EventType.APPROVAL_RESOLVED,
                message_id=record.message_id,
                user_id=user_id,
                content=result_text,
                metadata={
                    "approval_id": record.approval_id,
                    "tool_name": record.tool_name,
                    "summary": record.summary,
                    "status": status_label,
                    "reason": decision.reason,
                },
            )
        )

        action_note = (
            f"[Persetujuan {status_label.upper()} - {record.tool_name}] "
            f"{record.summary}\nHasil: {result_text}"
        )
        await self._history.append(
            user_id,
            [ChatMessage(role="assistant", content=action_note, created_at=resolved_at)],
        )

        return ApprovalResolutionData(
            approval_id=record.approval_id,
            tool_name=record.tool_name,
            summary=record.summary,
            status=status_label,
            result=result_text,
            resolved_at=resolved_at,
        )

    async def shutdown(self, grace_seconds: float = 10.0) -> None:
        if not self._tasks:
            return
        _, pending = await asyncio.wait(set(self._tasks), timeout=grace_seconds)
        for task in pending:
            task.cancel()
        await asyncio.gather(*pending, return_exceptions=True)

    # ------------------------------- internals -------------------------------

    async def _execute(
        self,
        actor: AuthenticatedUser,
        message_id: str,
        text: str,
        history: list[ChatMessage],
    ) -> None:
        user_id = str(actor.user_id)
        terminal: AgentEvent | None = None
        try:
            terminal = await self._drive(actor, message_id, text, history)
        except asyncio.CancelledError:
            terminal = self._error(user_id, message_id, "AGENT_CANCELLED", "Pemrosesan dibatalkan.")
            raise
        except TimeoutError:
            logger.warning("Sera run timeout user=%s message=%s", user_id, message_id)
            terminal = self._error(
                user_id, message_id, "AGENT_TIMEOUT", "Pemrosesan melebihi batas waktu."
            )
        except Exception:
            logger.exception("Sera run failed user=%s message=%s", user_id, message_id)
            terminal = self._error(
                user_id,
                message_id,
                "AGENT_ERROR",
                "Terjadi kesalahan saat memproses permintaan Anda.",
            )
        finally:
            await self._release(user_id, message_id)
            if terminal is not None:
                try:
                    await self._events.publish(terminal)
                except Exception:
                    logger.exception("Failed publishing terminal event user=%s", user_id)

    async def _drive(
        self,
        actor: AuthenticatedUser,
        message_id: str,
        text: str,
        history: list[ChatMessage],
    ) -> AgentEvent:
        user_id = str(actor.user_id)
        final_text = ""
        async with asyncio.timeout(self._settings.agent_run_timeout_seconds):
            async for item in self._runner.stream(
                actor=actor,
                message_id=message_id,
                message=text,
                history=history,
            ):
                if item.type is EventType.DONE:
                    final_text = item.content or ""
                    continue
                await self._events.publish(
                    AgentEvent(
                        type=item.type,
                        message_id=message_id,
                        user_id=user_id,
                        content=item.content,
                        metadata=item.metadata,
                    )
                )

        if final_text:
            await self._history.append(
                user_id,
                [ChatMessage("user", text), ChatMessage("assistant", final_text)],
            )
        return AgentEvent(
            type=EventType.DONE,
            message_id=message_id,
            user_id=user_id,
            content=final_text,
        )

    async def _release(self, user_id: str, token: str) -> None:
        try:
            await self._locks.release(user_id, token)
        except Exception:
            logger.exception("Failed releasing agent run lock user=%s", user_id)

    @staticmethod
    def _error(user_id: str, message_id: str, code: str, message: str) -> AgentEvent:
        return AgentEvent(
            type=EventType.ERROR,
            message_id=message_id,
            user_id=user_id,
            content=message,
            metadata={"code": code},
        )
