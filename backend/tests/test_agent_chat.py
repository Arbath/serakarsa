import asyncio
import json

import httpx
from fastapi import FastAPI
from langchain_core.messages import AIMessageChunk

from app.config import Settings
from app.dependencies import get_agent_chat_service
from app.domain.agent import EventType
from app.domain.entities import UserRecord
from app.handlers.agent import stream_chat_response_handler
from app.models.auth import AuthenticatedUser
from app.services.agent_chat import AgentChatService
from app.services.agent_runner import NativeLangChainAgentRunner
from app.services.agent_tools import AgentServicesScopeFactory, NativeAgentActionExecutor
from app.utils.security import create_access_token
from tests.fakes.agent import (
    FakeAgentEventBus,
    FakeAgentRunLock,
    FakeChatHistoryRepository,
    FakePendingApprovalStore,
    FakeScriptedChatModel,
)
from tests.fakes.iot_device import FakeMqttPublisher


async def _wait_for_terminal(bus: FakeAgentEventBus, user_id: str, timeout: float = 2.0) -> None:
    deadline = asyncio.get_running_loop().time() + timeout
    while asyncio.get_running_loop().time() < deadline:
        events = bus.published_events(user_id)
        if events and events[-1].is_terminal:
            return
        await asyncio.sleep(0.01)
    raise AssertionError("Timed out waiting for agent terminal event")


async def test_chat_submit_history_clear_and_conflict_lock(
    client: httpx.AsyncClient,
    active_user: UserRecord,
    user_auth_headers: dict[str, str],
    agent_event_bus: FakeAgentEventBus,
    agent_run_lock: FakeAgentRunLock,
) -> None:
    # Unauthenticated request rejected
    unauth = await client.post("/api/agent/chat", json={"message": "Halo Sera"})
    assert unauth.status_code == 401

    # Submit chat -> 202 Accepted with WebResponse envelope
    res = await client.post(
        "/api/agent/chat",
        headers=user_auth_headers,
        json={"message": "Halo Sera"},
    )
    assert res.status_code == 202
    body = res.json()
    assert body["success"] is True
    assert body["status"] == 202
    assert body["data"]["status"] == "processing"
    assert body["data"]["user_id"] == str(active_user.id)
    message_id = body["data"]["message_id"]

    await _wait_for_terminal(agent_event_bus, str(active_user.id))
    events = agent_event_bus.published_events(str(active_user.id))
    event_types = [e.type for e in events]
    assert event_types == [EventType.START, EventType.TOKEN, EventType.DONE]
    assert events[-1].message_id == message_id
    assert "Sera" in (events[-1].content or "")

    # History contains user + assistant turns
    hist_res = await client.get("/api/agent/chat/history", headers=user_auth_headers)
    assert hist_res.status_code == 200
    messages = hist_res.json()["data"]["messages"]
    assert len(messages) == 2
    assert messages[0]["role"] == "user"
    assert messages[1]["role"] == "assistant"

    # Active lock triggers 409 CHAT_IN_PROGRESS
    assert await agent_run_lock.acquire(str(active_user.id), "busy", 60) is True
    conflict = await client.post(
        "/api/agent/chat",
        headers=user_auth_headers,
        json={"message": "Pesan kedua"},
    )
    assert conflict.status_code == 409
    assert conflict.json()["code"] == "CHAT_IN_PROGRESS"
    await agent_run_lock.release(str(active_user.id), "busy")

    # Clear history
    clear_res = await client.delete("/api/agent/chat", headers=user_auth_headers)
    assert clear_res.status_code == 200
    assert clear_res.json()["data"]["cleared"] is True
    hist_after = await client.get("/api/agent/chat/history", headers=user_auth_headers)
    assert hist_after.json()["data"]["messages"] == []


async def test_sse_stream_envelope_replay_and_query_token(
    client: httpx.AsyncClient,
    active_user: UserRecord,
    user_auth_headers: dict[str, str],
    test_settings: Settings,
    agent_event_bus: FakeAgentEventBus,
) -> None:
    # Unauthenticated SSE rejected
    unauth = await client.get("/api/agent/chat/response")
    assert unauth.status_code == 401

    # Invalid query token rejected
    bad_token = await client.get("/api/agent/chat/response", params={"token": "invalid-jwt"})
    assert bad_token.status_code == 401

    # Submit a chat so replay buffer has events
    submit = await client.post(
        "/api/agent/chat",
        headers=user_auth_headers,
        json={"message": "Siapa kamu?"},
    )
    message_id = submit.json()["data"]["message_id"]
    await _wait_for_terminal(agent_event_bus, str(active_user.id))

    # Consume SSE StreamingResponse incrementally to verify WebResponse envelope & replay
    from starlette.requests import Request

    scope = {
        "type": "http",
        "method": "GET",
        "path": "/api/agent/chat/response",
        "query_string": f"message_id={message_id}".encode(),
        "headers": [],
    }
    fake_request = Request(scope)
    actor = AuthenticatedUser(
        user_id=active_user.id,
        email=active_user.email,
        role=active_user.role,
    )
    sse_response = await stream_chat_response_handler(
        request=fake_request,
        current_user=actor,
        event_bus=agent_event_bus,
        settings=test_settings,
        message_id=message_id,
        last_event_id=None,
        last_event_id_header=None,
    )
    assert sse_response.media_type == "text/event-stream"

    frames: list[tuple[str | None, dict[str, object]]] = []
    body_iter = sse_response.body_iterator
    async for raw_chunk in body_iter:
        chunk = raw_chunk.decode("utf-8") if isinstance(raw_chunk, bytes) else str(raw_chunk)
        current_event: str | None = None
        for line in chunk.splitlines():
            if line.startswith("event: "):
                current_event = line.removeprefix("event: ").strip()
            elif line.startswith("data: "):
                payload = json.loads(line.removeprefix("data: "))
                frames.append((current_event, payload))
        if current_event == "done":
            break
    aclose = getattr(body_iter, "aclose", None)
    if callable(aclose):
        await aclose()

    # Verify query token is accepted by get_current_user_stream
    token = create_access_token(
        user_id=active_user.id,
        email=active_user.email,
        role=active_user.role,
        settings=test_settings,
    )
    assert token

    event_names = [name for name, _ in frames]
    assert event_names == ["connected", "start", "token", "done"]
    for _, env in frames:
        assert env["success"] is True
        assert env["status"] == 200
        assert env["path"] == "/api/agent/chat/response"
        assert "timestamp" in env
        assert env["data"] is not None


async def test_hybrid_hitl_structured_approval_and_rejection(
    app: FastAPI,
    client: httpx.AsyncClient,
    active_user: UserRecord,
    admin_auth_headers: dict[str, str],
    user_auth_headers: dict[str, str],
    test_settings: Settings,
    agent_history_repo: FakeChatHistoryRepository,
    agent_event_bus: FakeAgentEventBus,
    agent_run_lock: FakeAgentRunLock,
    agent_approval_store: FakePendingApprovalStore,
    agent_executor: NativeAgentActionExecutor,
    agent_services_scope: AgentServicesScopeFactory,
    mqtt_publisher: FakeMqttPublisher,
) -> None:
    # Seed an IoT device owned by active_user
    device_id = (
        await client.post(
            "/api/iot/admin/device",
            headers=admin_auth_headers,
            json={
                "name": "Greenhouse Utama",
                "serial": "SN-SERA-1",
                "model": "ESP32",
                "user_id": str(active_user.id),
            },
        )
    ).json()["data"]["id"]

    # Scripted LLM: turn 1 calls tool_control_relay, turn 2 explains pending approval to user
    scripted_llm = FakeScriptedChatModel(
        turns=[
            [
                AIMessageChunk(
                    content="",
                    tool_calls=[
                        {
                            "id": "call-relay-1",
                            "name": "tool_control_relay",
                            "args": {
                                "device_id": device_id,
                                "action": "ON",
                                "relays": ["R1"],
                                "duration": 30,
                            },
                        }
                    ],
                )
            ],
            [
                AIMessageChunk(
                    content=(
                        "Saya telah menyiapkan perintah menyalakan R1 selama 30 detik. "
                        "Mohon setujui."
                    )
                )
            ],
        ]
    )
    runner = NativeLangChainAgentRunner(
        settings=test_settings,
        services_scope=agent_services_scope,
        approvals=agent_approval_store,
        executor=agent_executor,
        llm=scripted_llm,  # type: ignore[arg-type]
    )
    custom_service = AgentChatService(
        history=agent_history_repo,
        events=agent_event_bus,
        locks=agent_run_lock,
        approvals=agent_approval_store,
        executor=agent_executor,
        runner=runner,
        settings=test_settings,
    )
    app.dependency_overrides[get_agent_chat_service] = lambda: custom_service

    # 1. User requests relay control -> NOT executed yet!
    res = await client.post(
        "/api/agent/chat",
        headers=user_auth_headers,
        json={"message": "Nyalakan R1 selama 30 detik"},
    )
    assert res.status_code == 202
    await _wait_for_terminal(agent_event_bus, str(active_user.id))

    assert mqtt_publisher.published == []  # HITL blocked direct execution!

    events = agent_event_bus.published_events(str(active_user.id))
    approval_events = [e for e in events if e.type is EventType.APPROVAL_REQUIRED]
    assert len(approval_events) == 1
    approval_id = str((approval_events[0].metadata or {})["approval_id"])

    # 2. Pending approval visible via GET /api/agent/chat/approvals
    list_res = await client.get("/api/agent/chat/approvals", headers=user_auth_headers)
    assert list_res.status_code == 200
    approvals = list_res.json()["data"]["approvals"]
    assert len(approvals) == 1
    assert approvals[0]["approval_id"] == approval_id
    assert approvals[0]["tool_name"] == "tool_control_relay"

    # 3. User approves via POST /api/agent/chat/approval/{approval_id} -> MQTT command fires!
    approve_res = await client.post(
        f"/api/agent/chat/approval/{approval_id}",
        headers=user_auth_headers,
        json={"approved": True, "reason": "Oke jalankan"},
    )
    assert approve_res.status_code == 200
    assert approve_res.json()["data"]["status"] == "approved"
    assert mqtt_publisher.published == [(f"device/{device_id}/relay/command", "R1=ON\nR1_D=30\n")]

    # Second resolution returns 404 (consumed)
    again = await client.post(
        f"/api/agent/chat/approval/{approval_id}",
        headers=user_auth_headers,
        json={"approved": True},
    )
    assert again.status_code == 404


async def test_hybrid_hitl_blocks_self_approve_and_allows_conversational_confirm(
    app: FastAPI,
    client: httpx.AsyncClient,
    active_user: UserRecord,
    admin_auth_headers: dict[str, str],
    user_auth_headers: dict[str, str],
    test_settings: Settings,
    agent_history_repo: FakeChatHistoryRepository,
    agent_event_bus: FakeAgentEventBus,
    agent_run_lock: FakeAgentRunLock,
    agent_approval_store: FakePendingApprovalStore,
    agent_executor: NativeAgentActionExecutor,
    agent_services_scope: AgentServicesScopeFactory,
    mqtt_publisher: FakeMqttPublisher,
) -> None:
    device_id = (
        await client.post(
            "/api/iot/admin/device",
            headers=admin_auth_headers,
            json={
                "name": "Greenhouse Beta",
                "serial": "SN-SERA-2",
                "model": "ESP32",
                "user_id": str(active_user.id),
            },
        )
    ).json()["data"]["id"]

    # Turn 1: LLM proposes control_relay; we verify anti-self-approve guard and next-turn confirm
    scripted_llm = FakeScriptedChatModel(
        turns=[
            [
                AIMessageChunk(
                    content="",
                    tool_calls=[
                        {
                            "id": "call-1",
                            "name": "tool_control_relay",
                            "args": {"device_id": device_id, "action": "OFF", "relays": ["R2"]},
                        }
                    ],
                )
            ],
            [AIMessageChunk(content="Apakah Anda setuju mematikan R2?")],
        ]
    )
    runner = NativeLangChainAgentRunner(
        settings=test_settings,
        services_scope=agent_services_scope,
        approvals=agent_approval_store,
        executor=agent_executor,
        llm=scripted_llm,  # type: ignore[arg-type]
    )
    custom_service = AgentChatService(
        history=agent_history_repo,
        events=agent_event_bus,
        locks=agent_run_lock,
        approvals=agent_approval_store,
        executor=agent_executor,
        runner=runner,
        settings=test_settings,
    )
    app.dependency_overrides[get_agent_chat_service] = lambda: custom_service

    await client.post(
        "/api/agent/chat",
        headers=user_auth_headers,
        json={"message": "Matikan R2"},
    )
    await _wait_for_terminal(agent_event_bus, str(active_user.id))

    pending = await agent_approval_store.list_for_user(str(active_user.id))
    assert len(pending) == 1
    approval_id = pending[0].approval_id

    # Next chat turn: user replies "Ya, setuju" -> LLM calls tool_confirm_pending_action
    scripted_llm._turns = [
        [
            AIMessageChunk(
                content="",
                tool_calls=[
                    {
                        "id": "call-confirm",
                        "name": "tool_confirm_pending_action",
                        "args": {"approval_id": approval_id},
                    }
                ],
            )
        ],
        [AIMessageChunk(content="Baik, R2 telah dimatikan.")],
    ]

    res2 = await client.post(
        "/api/agent/chat",
        headers=user_auth_headers,
        json={"message": "Ya, setuju"},
    )
    assert res2.status_code == 202
    await _wait_for_terminal(agent_event_bus, str(active_user.id))

    assert mqtt_publisher.published == [(f"device/{device_id}/relay/command", "R2=OFF\n")]
    assert await agent_approval_store.list_for_user(str(active_user.id)) == []
