import asyncio
import logging
from collections.abc import AsyncIterator
from contextlib import asynccontextmanager
from typing import Any
from zoneinfo import ZoneInfo

from fastapi import FastAPI, Request, status
from fastapi.exceptions import RequestValidationError
from fastapi.middleware.cors import CORSMiddleware
from fastapi.openapi.utils import get_openapi
from fastapi.responses import JSONResponse
from redis.asyncio import Redis
from starlette.exceptions import HTTPException as StarletteHTTPException

from app.config import Settings, get_settings
from app.database import create_db_engine, create_session_factory
from app.domain.exceptions import AppError
from app.domain.rag import CultivationRetriever
from app.models.enums import ResponseCode
from app.routes.api import api_router
from app.services.agent_chat import AgentChatService
from app.services.agent_redis import (
    AgentRedisKeys,
    RedisAgentEventBus,
    RedisAgentRunLock,
    RedisChatHistoryRepository,
    RedisPendingApprovalStore,
)
from app.services.agent_runner import NativeLangChainAgentRunner
from app.services.agent_tools import (
    NativeAgentActionExecutor,
    build_sqlalchemy_agent_services_factory,
)
from app.services.fcm_push import init_firebase_app
from app.services.rag import FaissCultivationRetriever
from app.utils.response import build_response, format_validation_errors
from app.workers.mqtt import MqttBroadcaster, MqttWorker

logger = logging.getLogger(__name__)

OPENAPI_DESCRIPTION = """\
Monolithic REST API for **Serakarsa Greenhouse** — documenting Health, Authentication \
(register, login, Redis-backed OTP, refresh token rotation, password reset), User Management, \
In-App & Google FCM Push Notifications, Registered FCM Devices, IoT Devices \
(features, sensors, relays, live MQTT WSS commands, DB-synced Celery schedules, and streams), \
and **Sera AI Agent** (native ReAct chat, SSE streaming, and Human-in-the-Loop approvals).

**Authentication**

- **Bearer JWT (`HS256`)** — send `Authorization: Bearer <access_token>` on protected endpoints.
- Admin endpoints additionally require the `admin` role in the JWT claims.
- SSE & WebSocket streams accept `Authorization: Bearer <access_token>` or `?token=<jwt>`.

**Response envelope**

All `/api/*` JSON responses (success and error, including `422` validation errors) share the \
`WebResponse` envelope containing `success`, `status`, `code`, `message`, `path`, `timestamp`, \
`errors`, `meta`, and `data`.
"""

OPENAPI_TAGS = [
    {"name": "Health", "description": "Service liveness and environment health check"},
    {
        "name": "Auth",
        "description": "Register, login, Redis OTP, refresh token rotation, and reset password",
    },
    {"name": "User", "description": "Authenticated user profile and admin user management"},
    {
        "name": "Notification",
        "description": "User in-app notifications and Google FCM push broadcasts",
    },
    {"name": "Device", "description": "User FCM device token registration and management"},
    {
        "name": "IoT Device Features",
        "description": "Platform-wide IoT device feature catalog (admin only)",
    },
    {
        "name": "IoT Devices",
        "description": "IoT hardware device provisioning, listing, and user binding",
    },
    {
        "name": "IoT Sensors",
        "description": "Sensors attached to IoT devices and persisted telemetry",
    },
    {
        "name": "IoT Relays",
        "description": "Relays attached to IoT devices and live MQTT WSS relay commands",
    },
    {
        "name": "IoT Relay Schedules",
        "description": "PostgreSQL-synced UTC relay schedules executed by Celery Beat/Worker",
    },
    {
        "name": "IoT Streaming",
        "description": "Real-time MQTT telemetry and relay bridge over SSE and WebSocket",
    },
    {
        "name": "Agent",
        "description": "Sera AI Agent ReAct chat, SSE streaming, history, and HITL approvals",
    },
]


@asynccontextmanager
async def lifespan(app: FastAPI) -> AsyncIterator[None]:
    """Manage database, Redis, Firebase, MQTT WSS worker, and Sera agent lifecycle."""
    settings: Settings = app.state.settings
    db_engine = None
    redis_client: Redis | None = None
    agent_chat_service: AgentChatService | None = None

    if settings.async_database_url:
        db_engine = create_db_engine(settings.async_database_url)
        app.state.db_engine = db_engine
        app.state.session_factory = create_session_factory(db_engine)
    else:
        app.state.db_engine = None
        app.state.session_factory = None

    if settings.redis_url:
        redis_client = Redis.from_url(settings.redis_url, decode_responses=False)
        app.state.redis = redis_client
    else:
        app.state.redis = None

    app.state.firebase_app = init_firebase_app(settings)

    broadcaster: MqttBroadcaster = getattr(app.state, "mqtt_broadcaster", None) or MqttBroadcaster()
    app.state.mqtt_broadcaster = broadcaster
    mqtt_worker = MqttWorker(
        settings=settings,
        session_factory=app.state.session_factory,
        broadcaster=broadcaster,
    )
    app.state.mqtt_worker = mqtt_worker
    mqtt_worker.start()

    rag_retriever: CultivationRetriever | None = None
    if settings.rag_enabled:
        try:
            rag_retriever = await asyncio.to_thread(
                FaissCultivationRetriever.load_or_build,
                settings,
            )
        except Exception:
            logger.exception(
                "Failed initializing local FAISS RAG retriever; continuing without RAG"
            )
    app.state.rag_retriever = rag_retriever

    if redis_client is not None:
        agent_keys = AgentRedisKeys(settings.agent_redis_key_prefix)
        event_bus = RedisAgentEventBus(
            redis_client,
            agent_keys,
            replay_ttl_seconds=settings.agent_event_replay_ttl_seconds,
            seq_ttl_seconds=settings.agent_history_ttl_seconds,
        )
        history_repo = RedisChatHistoryRepository(
            redis_client,
            agent_keys,
            ttl_seconds=settings.agent_history_ttl_seconds,
            max_messages=settings.agent_history_max_messages,
        )
        run_lock = RedisAgentRunLock(redis_client, agent_keys)
        approval_store = RedisPendingApprovalStore(redis_client, agent_keys)
        services_scope = build_sqlalchemy_agent_services_factory(
            settings=settings,
            session_factory=app.state.session_factory,
            redis_client=redis_client,
            firebase_app=app.state.firebase_app,
            mqtt_publisher=mqtt_worker,
        )
        executor = NativeAgentActionExecutor(
            services_scope=services_scope,
            tz=ZoneInfo(settings.agent_timezone),
        )
        runner = NativeLangChainAgentRunner(
            settings=settings,
            services_scope=services_scope,
            approvals=approval_store,
            executor=executor,
            rag_retriever=rag_retriever,
        )
        agent_chat_service = AgentChatService(
            history=history_repo,
            events=event_bus,
            locks=run_lock,
            approvals=approval_store,
            executor=executor,
            runner=runner,
            settings=settings,
        )
        app.state.agent_event_bus = event_bus
        app.state.agent_chat_service = agent_chat_service
    else:
        app.state.agent_event_bus = None
        app.state.agent_chat_service = None

    try:
        yield
    finally:
        if agent_chat_service is not None:
            await agent_chat_service.shutdown()
        await mqtt_worker.stop()
        if redis_client is not None:
            await redis_client.aclose()
        if db_engine is not None:
            await db_engine.dispose()


def _http_status_to_code(status_code: int) -> ResponseCode:
    mapping = {
        status.HTTP_400_BAD_REQUEST: ResponseCode.VALIDATION_ERROR,
        status.HTTP_401_UNAUTHORIZED: ResponseCode.AUTH_INVALID_CREDENTIALS,
        status.HTTP_403_FORBIDDEN: ResponseCode.PERMISSION_DENIED,
        status.HTTP_404_NOT_FOUND: ResponseCode.NOT_FOUND,
        status.HTTP_409_CONFLICT: ResponseCode.CONFLICT,
        status.HTTP_422_UNPROCESSABLE_CONTENT: ResponseCode.VALIDATION_ERROR,
    }
    return mapping.get(status_code, ResponseCode.INTERNAL_ERROR)


def _normalize_validation_responses(schema: dict[str, Any]) -> None:
    """Replace FastAPI default 422 HTTPValidationError refs with our WebResponse error envelope."""
    error_ref = "#/components/schemas/WebResponse_NoneType_"
    paths = schema.get("paths", {})
    if isinstance(paths, dict):
        for path_item in paths.values():
            if not isinstance(path_item, dict):
                continue
            for operation in path_item.values():
                if not isinstance(operation, dict):
                    continue
                responses = operation.get("responses", {})
                if not isinstance(responses, dict):
                    continue
                resp_422 = responses.get("422")
                if not isinstance(resp_422, dict):
                    continue
                json_content = resp_422.get("content", {}).get("application/json", {})
                if (
                    isinstance(json_content, dict)
                    and json_content.get("schema", {}).get("$ref")
                    == "#/components/schemas/HTTPValidationError"
                ):
                    json_content["schema"] = {"$ref": error_ref}

    schemas = schema.get("components", {}).get("schemas", {})
    if isinstance(schemas, dict):
        schemas.pop("HTTPValidationError", None)
        schemas.pop("ValidationError", None)


def create_app(settings: Settings | None = None) -> FastAPI:
    """Create and configure the FastAPI application instance."""
    app_settings = settings or get_settings()

    app = FastAPI(
        title=app_settings.app_name,
        version="0.1.0",
        description=OPENAPI_DESCRIPTION,
        openapi_tags=OPENAPI_TAGS,
        servers=[
            {"url": "https://serakarsa.teknohole.com", "description": "Production"},
            {"url": "http://localhost:8000", "description": "Local development"},
        ],
        lifespan=lifespan,
    )
    app.state.settings = app_settings
    app.state.mqtt_broadcaster = MqttBroadcaster()
    app.state.mqtt_worker = None
    app.state.rag_retriever = None
    app.state.agent_event_bus = None
    app.state.agent_chat_service = None

    allow_credentials = "*" not in app_settings.cors_origins
    app.add_middleware(
        CORSMiddleware,
        allow_origins=app_settings.cors_origins,
        allow_credentials=allow_credentials,
        allow_methods=["*"],
        allow_headers=["*"],
    )

    @app.exception_handler(AppError)
    async def app_error_handler(request: Request, exc: AppError) -> JSONResponse:
        return build_response(
            request,
            status_code=exc.status_code,
            code=exc.code,
            message=exc.message,
            errors=exc.errors,
            data=None,
            success=False,
        )

    @app.exception_handler(RequestValidationError)
    async def validation_error_handler(
        request: Request,
        exc: RequestValidationError,
    ) -> JSONResponse:
        raw_errors = exc.errors()
        for err in raw_errors:
            loc = err.get("loc", ())
            err_type = str(err.get("type", ""))
            if loc and loc[0] == "path" and "uuid" in err_type:
                return build_response(
                    request,
                    status_code=status.HTTP_400_BAD_REQUEST,
                    code=ResponseCode.VALIDATION_ERROR,
                    message="URL Path Error: Invalid UUID",
                    errors=None,
                    data=None,
                    success=False,
                )
        return build_response(
            request,
            status_code=status.HTTP_422_UNPROCESSABLE_CONTENT,
            code=ResponseCode.VALIDATION_ERROR,
            message="Validation error",
            errors=format_validation_errors(raw_errors),
            data=None,
            success=False,
        )

    @app.exception_handler(StarletteHTTPException)
    async def http_exception_handler(
        request: Request,
        exc: StarletteHTTPException,
    ) -> JSONResponse:
        return build_response(
            request,
            status_code=exc.status_code,
            code=_http_status_to_code(exc.status_code),
            message=str(exc.detail),
            errors=None,
            data=None,
            success=False,
        )

    @app.exception_handler(Exception)
    async def unhandled_exception_handler(request: Request, exc: Exception) -> JSONResponse:
        logger.exception("Unhandled error on %s %s", request.method, request.url.path)
        return build_response(
            request,
            status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
            code=ResponseCode.INTERNAL_ERROR,
            message="Internal server error",
            errors=None,
            data=None,
            success=False,
        )

    app.include_router(api_router)

    def custom_openapi() -> dict[str, Any]:
        if app.openapi_schema is not None:
            return app.openapi_schema
        schema = get_openapi(
            title=app.title,
            version=app.version,
            description=app.description,
            routes=app.routes,
            tags=app.openapi_tags,
            servers=app.servers,
        )
        _normalize_validation_responses(schema)
        app.openapi_schema = schema
        return schema

    app.openapi = custom_openapi  # type: ignore[method-assign]
    return app


app = create_app()
