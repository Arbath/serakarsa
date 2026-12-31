import logging
import uuid
from collections.abc import AsyncIterator, Sequence
from datetime import datetime
from typing import Any
from zoneinfo import ZoneInfo

from langchain_core.language_models import BaseChatModel
from langchain_core.messages import (
    AIMessage,
    AIMessageChunk,
    BaseMessage,
    HumanMessage,
    SystemMessage,
    ToolMessage,
)
from langchain_openai import ChatOpenAI
from pydantic import SecretStr, ValidationError

from app.config import Settings
from app.domain.agent import (
    AgentActionExecutorProtocol,
    AgentStreamItem,
    ChatMessage,
    EventType,
    PendingApprovalStoreProtocol,
)
from app.domain.rag import CultivationRetriever
from app.models.auth import AuthenticatedUser
from app.services.agent_prompts import build_sera_system_prompt
from app.services.agent_tools import (
    AgentServicesScopeFactory,
    build_sera_tools,
    redact_approval_args,
)

logger = logging.getLogger(__name__)

_MAX_TOOL_RESULT_CHARS = 2000


def _text_of(content: Any) -> str:
    """Extract plain text from a LangChain message `content` (str or list of content blocks)."""
    if isinstance(content, str):
        return content
    if isinstance(content, list):
        parts: list[str] = []
        for block in content:
            if isinstance(block, str):
                parts.append(block)
            elif isinstance(block, dict) and block.get("type") == "text":
                parts.append(str(block.get("text", "")))
        return "".join(parts)
    return ""


def build_deepseek_chat_model(settings: Settings) -> ChatOpenAI:
    """Build an OpenAI-compatible ChatOpenAI model configured for DeepSeek."""
    if not settings.deepseek_api_key.strip():
        raise RuntimeError("DEEPSEEK_API_KEY is not configured")
    return ChatOpenAI(
        model=settings.deepseek_model,
        temperature=settings.agent_llm_temperature,
        api_key=SecretStr(settings.deepseek_api_key),
        base_url=settings.deepseek_base_url,
        timeout=settings.agent_llm_timeout_seconds,
        max_retries=2,
        streaming=True,
    )


class NativeLangChainAgentRunner:
    """Native async ReAct streaming runner built on `langchain-core` + `langchain-openai`."""

    def __init__(
        self,
        *,
        settings: Settings,
        services_scope: AgentServicesScopeFactory,
        approvals: PendingApprovalStoreProtocol,
        executor: AgentActionExecutorProtocol,
        rag_retriever: CultivationRetriever | None = None,
        llm: BaseChatModel | None = None,
    ) -> None:
        self._settings = settings
        self._services_scope = services_scope
        self._approvals = approvals
        self._executor = executor
        self._rag_retriever = rag_retriever
        self._llm = llm

    def _resolve_llm(self) -> BaseChatModel:
        if self._llm is None:
            self._llm = build_deepseek_chat_model(self._settings)
        return self._llm

    async def stream(
        self,
        *,
        actor: AuthenticatedUser,
        message_id: str,
        message: str,
        history: Sequence[ChatMessage],
    ) -> AsyncIterator[AgentStreamItem]:
        tz = ZoneInfo(self._settings.agent_timezone)
        now = datetime.now(tz)
        side_events: list[AgentStreamItem] = []

        async def _collect_side_event(item: AgentStreamItem) -> None:
            side_events.append(item)

        tools = build_sera_tools(
            actor=actor,
            message_id=message_id,
            services_scope=self._services_scope,
            approvals=self._approvals,
            executor=self._executor,
            tz=tz,
            approval_ttl_seconds=self._settings.agent_approval_ttl_seconds,
            rag_retriever=self._rag_retriever,
            on_event=_collect_side_event,
        )
        tool_map = {t.name: t for t in tools}

        llm = self._resolve_llm()
        model_with_tools = llm.bind_tools(tools)

        lc_messages: list[BaseMessage] = [
            SystemMessage(content=build_sera_system_prompt(now, actor)),
        ]
        for turn in history:
            if turn.role == "user":
                lc_messages.append(HumanMessage(content=turn.content))
            else:
                lc_messages.append(AIMessage(content=turn.content))
        lc_messages.append(HumanMessage(content=message))

        max_steps = max(1, self._settings.agent_recursion_limit)
        last_text = ""

        for _step in range(max_steps):
            assembled: AIMessageChunk | None = None
            step_streamed_any = False

            async for raw_chunk in model_with_tools.astream(lc_messages):
                if isinstance(raw_chunk, AIMessageChunk):
                    assembled = raw_chunk if assembled is None else assembled + raw_chunk
                    text_piece = _text_of(raw_chunk.content)
                    if text_piece:
                        step_streamed_any = True
                        yield AgentStreamItem(EventType.TOKEN, text_piece)
                elif isinstance(raw_chunk, AIMessage):
                    assembled = AIMessageChunk(
                        content=raw_chunk.content,
                        tool_calls=list(raw_chunk.tool_calls or []),
                    )

            if assembled is None:
                break

            tool_calls = list(assembled.tool_calls or [])
            content_text = _text_of(assembled.content)
            lc_messages.append(AIMessage(content=assembled.content, tool_calls=tool_calls))

            if not tool_calls:
                last_text = content_text
                if last_text and not step_streamed_any:
                    yield AgentStreamItem(EventType.TOKEN, last_text)
                yield AgentStreamItem(EventType.DONE, last_text)
                return

            for call in tool_calls:
                tool_name = str(call.get("name", ""))
                tool_args = dict(call.get("args") or {})
                call_id = str(call.get("id") or uuid.uuid4().hex)

                yield AgentStreamItem(
                    EventType.TOOL_CALL,
                    content=tool_name,
                    metadata={"id": call_id, "args": redact_approval_args(tool_args)},
                )

                selected_tool = tool_map.get(tool_name)
                if selected_tool is None:
                    raw_result = f"GAGAL: Tool '{tool_name}' tidak tersedia untuk peran Anda."
                else:
                    try:
                        invoked = await selected_tool.ainvoke(tool_args)
                        raw_result = invoked if isinstance(invoked, str) else str(invoked)
                    except ValidationError as exc:
                        raw_result = f"GAGAL VALIDASI ARGUMEN: {exc}"
                    except Exception as exc:
                        logger.exception("Error invoking Sera tool '%s'", tool_name)
                        raw_result = f"GAGAL MENJALANKAN TOOL: {exc}"

                while side_events:
                    yield side_events.pop(0)

                display_result = (
                    raw_result[:_MAX_TOOL_RESULT_CHARS] + "…"
                    if len(raw_result) > _MAX_TOOL_RESULT_CHARS
                    else raw_result
                )
                yield AgentStreamItem(
                    EventType.TOOL_RESULT,
                    content=display_result,
                    metadata={"tool": tool_name, "tool_call_id": call_id},
                )
                lc_messages.append(
                    ToolMessage(content=raw_result, tool_call_id=call_id, name=tool_name)
                )

        fallback_text = (
            last_text
            or "Maaf, pemrosesan mencapai batas langkah maksimum. Mohon perjelas permintaan Anda."
        )
        yield AgentStreamItem(EventType.TOKEN, fallback_text)
        yield AgentStreamItem(EventType.DONE, fallback_text)
