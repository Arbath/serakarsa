from collections.abc import AsyncIterator
from typing import Annotated

import firebase_admin
from fastapi import Depends, Query
from fastapi.security import HTTPAuthorizationCredentials, HTTPBearer
from redis.asyncio import Redis
from sqlalchemy.ext.asyncio import AsyncSession, async_sessionmaker
from starlette.requests import HTTPConnection

from app.config import Settings, get_settings
from app.domain.agent import AgentChatServiceProtocol, AgentEventBusProtocol
from app.domain.auth import AuthServiceProtocol
from app.domain.device import DeviceServiceProtocol
from app.domain.exceptions import ForbiddenError, UnauthorizedError
from app.domain.health import HealthServiceProtocol
from app.domain.iot_device import (
    DeviceFeatureRepositoryProtocol,
    DeviceRelayRepositoryProtocol,
    DeviceSchedulerRepositoryProtocol,
    DeviceSensorRepositoryProtocol,
    IotDeviceRepositoryProtocol,
    IotDeviceServiceProtocol,
    MqttBroadcasterProtocol,
    MqttPublisherProtocol,
)
from app.domain.notification import FcmPushProtocol, NotificationServiceProtocol
from app.domain.otp import OtpSenderProtocol, OtpStoreProtocol
from app.domain.rag import CultivationRetriever
from app.domain.repositories import (
    DeviceRepositoryProtocol,
    NotificationRepositoryProtocol,
    TokenRepositoryProtocol,
    UserRepositoryProtocol,
)
from app.domain.user import UserServiceProtocol
from app.models.auth import AuthenticatedUser
from app.models.enums import RoleUsers
from app.services.auth import AuthService
from app.services.device import DeviceService
from app.services.fcm_push import GoogleFcmPushService
from app.services.health import HealthService
from app.services.iot_device import IotDeviceService
from app.services.notification import NotificationService
from app.services.otp_sender import SmtpOtpSender
from app.services.otp_store import RedisOtpStore
from app.services.repositories.device_repository import SQLAlchemyDeviceRepository
from app.services.repositories.iot_device_repository import (
    SQLAlchemyDeviceFeatureRepository,
    SQLAlchemyDeviceRelayRepository,
    SQLAlchemyDeviceSchedulerRepository,
    SQLAlchemyDeviceSensorRepository,
    SQLAlchemyIotDeviceRepository,
)
from app.services.repositories.notification_repository import SQLAlchemyNotificationRepository
from app.services.repositories.token_repository import SQLAlchemyTokenRepository
from app.services.repositories.user_repository import SQLAlchemyUserRepository
from app.services.user import UserService
from app.workers.mqtt import MqttBroadcaster


def get_app_settings(conn: HTTPConnection) -> Settings:
    """Provide application settings for FastAPI HTTP and WebSocket dependency injection."""
    settings: Settings | None = getattr(conn.app.state, "settings", None)
    return settings if settings is not None else get_settings()


async def get_db_session(conn: HTTPConnection) -> AsyncIterator[AsyncSession]:
    """Yield an async SQLAlchemy session scoped to a single HTTP/WebSocket request."""
    session_factory: async_sessionmaker[AsyncSession] | None = getattr(
        conn.app.state, "session_factory", None
    )
    if session_factory is None:
        raise RuntimeError("Database session factory is not initialized")
    async with session_factory() as session:
        try:
            yield session
        except Exception:
            await session.rollback()
            raise


def get_redis_client(conn: HTTPConnection) -> Redis:
    """Provide the shared async Redis client attached to app state."""
    redis_client: Redis | None = getattr(conn.app.state, "redis", None)
    if redis_client is None:
        raise RuntimeError("Redis client is not initialized")
    return redis_client


def get_firebase_app(conn: HTTPConnection) -> firebase_admin.App | None:
    """Provide the optional Firebase Admin app initialized in lifespan."""
    app_instance: firebase_admin.App | None = getattr(conn.app.state, "firebase_app", None)
    return app_instance


def get_mqtt_broadcaster(conn: HTTPConnection) -> MqttBroadcasterProtocol:
    """Provide the shared MQTT message broadcaster for SSE and WebSocket streams."""
    broadcaster: MqttBroadcasterProtocol | None = getattr(conn.app.state, "mqtt_broadcaster", None)
    if broadcaster is None:
        broadcaster = MqttBroadcaster()
        conn.app.state.mqtt_broadcaster = broadcaster
    return broadcaster


def get_mqtt_publisher(conn: HTTPConnection) -> MqttPublisherProtocol:
    """Provide the shared MQTT publisher managed by the FastAPI lifespan."""
    publisher: MqttPublisherProtocol | None = getattr(conn.app.state, "mqtt_worker", None)
    if publisher is None:
        raise RuntimeError("MQTT publisher is not initialized")
    return publisher


def get_agent_event_bus(conn: HTTPConnection) -> AgentEventBusProtocol:
    """Provide the shared Agent SSE event bus initialized in lifespan."""
    bus: AgentEventBusProtocol | None = getattr(conn.app.state, "agent_event_bus", None)
    if bus is None:
        raise RuntimeError("Agent event bus is not initialized")
    return bus


def get_agent_chat_service(conn: HTTPConnection) -> AgentChatServiceProtocol:
    """Provide the shared Sera AgentChatService initialized in lifespan."""
    service: AgentChatServiceProtocol | None = getattr(conn.app.state, "agent_chat_service", None)
    if service is None:
        raise RuntimeError("Agent chat service is not initialized")
    return service


def get_rag_retriever(conn: HTTPConnection) -> CultivationRetriever | None:
    """Provide the singleton cultivation SOP retriever initialized in lifespan."""
    retriever: CultivationRetriever | None = getattr(conn.app.state, "rag_retriever", None)
    return retriever


def get_user_repository(
    session: Annotated[AsyncSession, Depends(get_db_session)],
) -> UserRepositoryProtocol:
    """Provide the SQLAlchemy user repository."""
    return SQLAlchemyUserRepository(session=session)


def get_token_repository(
    session: Annotated[AsyncSession, Depends(get_db_session)],
) -> TokenRepositoryProtocol:
    """Provide the SQLAlchemy token repository."""
    return SQLAlchemyTokenRepository(session=session)


def get_notification_repository(
    session: Annotated[AsyncSession, Depends(get_db_session)],
) -> NotificationRepositoryProtocol:
    """Provide the SQLAlchemy notification repository."""
    return SQLAlchemyNotificationRepository(session=session)


def get_device_repository(
    session: Annotated[AsyncSession, Depends(get_db_session)],
) -> DeviceRepositoryProtocol:
    """Provide the SQLAlchemy device repository."""
    return SQLAlchemyDeviceRepository(session=session)


def get_otp_store(
    redis_client: Annotated[Redis, Depends(get_redis_client)],
) -> OtpStoreProtocol:
    """Provide the Redis-backed OTP store."""
    return RedisOtpStore(redis_client=redis_client)


def get_otp_sender(
    settings: Annotated[Settings, Depends(get_app_settings)],
) -> OtpSenderProtocol:
    """Provide the OTP delivery service."""
    return SmtpOtpSender(settings=settings)


def get_fcm_push(
    firebase_app: Annotated[firebase_admin.App | None, Depends(get_firebase_app)],
) -> FcmPushProtocol:
    """Provide the Google FCM push dispatcher."""
    return GoogleFcmPushService(firebase_app=firebase_app)


def get_health_service(
    settings: Annotated[Settings, Depends(get_app_settings)],
) -> HealthServiceProtocol:
    """Provide the concrete health service implementation."""
    return HealthService(settings=settings)


def get_notification_service(
    notification_repo: Annotated[
        NotificationRepositoryProtocol, Depends(get_notification_repository)
    ],
    device_repo: Annotated[DeviceRepositoryProtocol, Depends(get_device_repository)],
    user_repo: Annotated[UserRepositoryProtocol, Depends(get_user_repository)],
    fcm_push: Annotated[FcmPushProtocol, Depends(get_fcm_push)],
) -> NotificationServiceProtocol:
    """Provide the concrete notification service implementation."""
    return NotificationService(
        notification_repo=notification_repo,
        device_repo=device_repo,
        user_repo=user_repo,
        fcm_push=fcm_push,
    )


def get_device_feature_repository(
    session: Annotated[AsyncSession, Depends(get_db_session)],
) -> DeviceFeatureRepositoryProtocol:
    """Provide the SQLAlchemy IoT device feature repository."""
    return SQLAlchemyDeviceFeatureRepository(session=session)


def get_iot_device_repository(
    session: Annotated[AsyncSession, Depends(get_db_session)],
) -> IotDeviceRepositoryProtocol:
    """Provide the SQLAlchemy IoT device repository."""
    return SQLAlchemyIotDeviceRepository(session=session)


def get_device_sensor_repository(
    session: Annotated[AsyncSession, Depends(get_db_session)],
) -> DeviceSensorRepositoryProtocol:
    """Provide the SQLAlchemy IoT device sensor repository."""
    return SQLAlchemyDeviceSensorRepository(session=session)


def get_device_relay_repository(
    session: Annotated[AsyncSession, Depends(get_db_session)],
) -> DeviceRelayRepositoryProtocol:
    """Provide the SQLAlchemy IoT device relay repository."""
    return SQLAlchemyDeviceRelayRepository(session=session)


def get_device_scheduler_repository(
    session: Annotated[AsyncSession, Depends(get_db_session)],
) -> DeviceSchedulerRepositoryProtocol:
    """Provide the SQLAlchemy IoT relay scheduler repository."""
    return SQLAlchemyDeviceSchedulerRepository(session=session)


def get_iot_device_service(
    feature_repo: Annotated[
        DeviceFeatureRepositoryProtocol, Depends(get_device_feature_repository)
    ],
    device_repo: Annotated[IotDeviceRepositoryProtocol, Depends(get_iot_device_repository)],
    sensor_repo: Annotated[DeviceSensorRepositoryProtocol, Depends(get_device_sensor_repository)],
    relay_repo: Annotated[DeviceRelayRepositoryProtocol, Depends(get_device_relay_repository)],
    scheduler_repo: Annotated[
        DeviceSchedulerRepositoryProtocol, Depends(get_device_scheduler_repository)
    ],
    mqtt_publisher: Annotated[MqttPublisherProtocol, Depends(get_mqtt_publisher)],
) -> IotDeviceServiceProtocol:
    """Provide the concrete IoT device service implementation."""
    return IotDeviceService(
        feature_repo=feature_repo,
        device_repo=device_repo,
        sensor_repo=sensor_repo,
        relay_repo=relay_repo,
        scheduler_repo=scheduler_repo,
        mqtt_publisher=mqtt_publisher,
    )


def get_device_service(
    device_repo: Annotated[DeviceRepositoryProtocol, Depends(get_device_repository)],
    user_repo: Annotated[UserRepositoryProtocol, Depends(get_user_repository)],
) -> DeviceServiceProtocol:
    """Provide the concrete device service implementation."""
    return DeviceService(device_repo=device_repo, user_repo=user_repo)


def get_auth_service(
    settings: Annotated[Settings, Depends(get_app_settings)],
    user_repo: Annotated[UserRepositoryProtocol, Depends(get_user_repository)],
    token_repo: Annotated[TokenRepositoryProtocol, Depends(get_token_repository)],
    otp_store: Annotated[OtpStoreProtocol, Depends(get_otp_store)],
    otp_sender: Annotated[OtpSenderProtocol, Depends(get_otp_sender)],
    notification_service: Annotated[NotificationServiceProtocol, Depends(get_notification_service)],
) -> AuthServiceProtocol:
    """Provide the concrete auth service implementation."""
    return AuthService(
        settings=settings,
        user_repo=user_repo,
        token_repo=token_repo,
        otp_store=otp_store,
        otp_sender=otp_sender,
        notification_service=notification_service,
    )


def get_user_service(
    user_repo: Annotated[UserRepositoryProtocol, Depends(get_user_repository)],
    token_repo: Annotated[TokenRepositoryProtocol, Depends(get_token_repository)],
    notification_service: Annotated[NotificationServiceProtocol, Depends(get_notification_service)],
) -> UserServiceProtocol:
    """Provide the concrete user service implementation."""
    return UserService(
        user_repo=user_repo,
        token_repo=token_repo,
        notification_service=notification_service,
    )


bearer_scheme = HTTPBearer(
    scheme_name="bearerAuth",
    bearerFormat="JWT",
    description=(
        "HS256 JWT access token returned by login, register verify, refresh, or reset password."
    ),
    auto_error=False,
)


def extract_bearer_credentials(
    credentials: HTTPAuthorizationCredentials | None,
) -> str:
    """Extract the raw JWT from HTTPBearer credentials."""
    if credentials is None or credentials.scheme.lower() != "bearer" or not credentials.credentials:
        raise UnauthorizedError("Missing Authorization header")
    return credentials.credentials.strip()


def get_current_user(
    auth_service: Annotated[AuthServiceProtocol, Depends(get_auth_service)],
    credentials: Annotated[HTTPAuthorizationCredentials | None, Depends(bearer_scheme)] = None,
) -> AuthenticatedUser:
    """Authenticate the caller using a Bearer JWT."""
    token = extract_bearer_credentials(credentials)
    return auth_service.verify_access_token(token)


def get_current_user_stream(
    auth_service: Annotated[AuthServiceProtocol, Depends(get_auth_service)],
    credentials: Annotated[HTTPAuthorizationCredentials | None, Depends(bearer_scheme)] = None,
    token: Annotated[
        str | None,
        Query(
            description=(
                "Optional JWT access token fallback for browser EventSource/WebSocket clients "
                "that cannot set the Authorization header."
            ),
        ),
    ] = None,
) -> AuthenticatedUser:
    """Authenticate streaming endpoints via Authorization Bearer header or `?token=` query."""
    if (
        credentials is not None
        and credentials.scheme.lower() == "bearer"
        and credentials.credentials
    ):
        raw_token = credentials.credentials.strip()
    elif token and token.strip():
        raw_token = token.strip()
    else:
        raise UnauthorizedError("Missing Authorization header")
    return auth_service.verify_access_token(raw_token)


def require_admin(
    current_user: Annotated[AuthenticatedUser, Depends(get_current_user)],
) -> AuthenticatedUser:
    """Ensure the authenticated user has the admin role."""
    if current_user.role != RoleUsers.ADMIN:
        raise ForbiddenError("Insufficient permissions: Admin required")
    return current_user
