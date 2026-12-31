from collections.abc import AsyncIterator, Iterator
from contextlib import asynccontextmanager
from datetime import UTC, datetime
from zoneinfo import ZoneInfo

import httpx
import pytest
from fastapi import FastAPI
from langchain_core.messages import AIMessageChunk

from app.config import Settings
from app.dependencies import (
    get_agent_chat_service,
    get_agent_event_bus,
    get_device_feature_repository,
    get_device_relay_repository,
    get_device_repository,
    get_device_scheduler_repository,
    get_device_sensor_repository,
    get_fcm_push,
    get_iot_device_repository,
    get_mqtt_broadcaster,
    get_mqtt_publisher,
    get_notification_repository,
    get_otp_sender,
    get_otp_store,
    get_token_repository,
    get_user_repository,
)
from app.domain.entities import UserRecord
from app.main import create_app
from app.models.enums import GenderUsers, RoleUsers, StatusUsers
from app.services.agent_chat import AgentChatService
from app.services.agent_runner import NativeLangChainAgentRunner
from app.services.agent_tools import (
    AgentServicesBundle,
    AgentServicesScopeFactory,
    NativeAgentActionExecutor,
)
from app.services.auth import AuthService
from app.services.device import DeviceService
from app.services.iot_device import IotDeviceService
from app.services.notification import NotificationService
from app.services.user import UserService
from app.utils.security import create_access_token, hash_password
from app.utils.uuid import generate_uuid7
from app.workers.mqtt import MqttBroadcaster
from tests.fakes.agent import (
    FakeAgentEventBus,
    FakeAgentRunLock,
    FakeChatHistoryRepository,
    FakePendingApprovalStore,
    FakeScriptedChatModel,
)
from tests.fakes.iot_device import (
    FakeDeviceFeatureRepository,
    FakeDeviceRelayRepository,
    FakeDeviceSchedulerRepository,
    FakeDeviceSensorRepository,
    FakeIotDeviceRepository,
    FakeMqttPublisher,
)
from tests.fakes.notification import (
    FakeDeviceRepository,
    FakeFcmPushService,
    FakeNotificationRepository,
)
from tests.fakes.otp import FakeOtpSender, FakeOtpStore
from tests.fakes.rag import FakeCultivationRetriever
from tests.fakes.repositories import FakeTokenRepository, FakeUserRepository


@pytest.fixture
def test_settings() -> Settings:
    """Provide isolated test settings without touching external Postgres or Redis."""
    return Settings(
        app_name="Serakarsa Test API",
        app_env="test",
        cors_origins=["http://localhost:3000"],
        secret_key="test-secret-key-for-hs256-unit-tests-only-32bytes",
        algorithm="HS256",
        access_token_expire_minutes=60,
        refresh_token_expire_days=7,
        database_url="",
        redis_url="",
        otp_expire_seconds=300,
        otp_rate_limit_max_attempts=3,
        otp_rate_limit_window_seconds=300,
        rag_enabled=False,
    )


@pytest.fixture
def user_repo() -> FakeUserRepository:
    return FakeUserRepository()


@pytest.fixture
def token_repo() -> FakeTokenRepository:
    return FakeTokenRepository()


@pytest.fixture
def otp_store() -> FakeOtpStore:
    return FakeOtpStore()


@pytest.fixture
def otp_sender() -> FakeOtpSender:
    return FakeOtpSender()


@pytest.fixture
def notification_repo() -> FakeNotificationRepository:
    return FakeNotificationRepository()


@pytest.fixture
def device_repo() -> FakeDeviceRepository:
    return FakeDeviceRepository()


@pytest.fixture
def fcm_push() -> FakeFcmPushService:
    return FakeFcmPushService()


@pytest.fixture
def feature_repo() -> FakeDeviceFeatureRepository:
    return FakeDeviceFeatureRepository()


@pytest.fixture
def iot_device_repo(feature_repo: FakeDeviceFeatureRepository) -> FakeIotDeviceRepository:
    return FakeIotDeviceRepository(feature_repo=feature_repo)


@pytest.fixture
def sensor_repo() -> FakeDeviceSensorRepository:
    return FakeDeviceSensorRepository()


@pytest.fixture
def relay_repo() -> FakeDeviceRelayRepository:
    return FakeDeviceRelayRepository()


@pytest.fixture
def scheduler_repo() -> FakeDeviceSchedulerRepository:
    return FakeDeviceSchedulerRepository()


@pytest.fixture
def mqtt_publisher() -> FakeMqttPublisher:
    return FakeMqttPublisher()


@pytest.fixture
def mqtt_broadcaster() -> MqttBroadcaster:
    return MqttBroadcaster()


@pytest.fixture
def agent_history_repo() -> FakeChatHistoryRepository:
    return FakeChatHistoryRepository()


@pytest.fixture
def agent_event_bus() -> FakeAgentEventBus:
    return FakeAgentEventBus()


@pytest.fixture
def agent_run_lock() -> FakeAgentRunLock:
    return FakeAgentRunLock()


@pytest.fixture
def agent_approval_store() -> FakePendingApprovalStore:
    return FakePendingApprovalStore()


@pytest.fixture
def agent_services_scope(
    test_settings: Settings,
    user_repo: FakeUserRepository,
    token_repo: FakeTokenRepository,
    otp_store: FakeOtpStore,
    otp_sender: FakeOtpSender,
    notification_repo: FakeNotificationRepository,
    device_repo: FakeDeviceRepository,
    fcm_push: FakeFcmPushService,
    feature_repo: FakeDeviceFeatureRepository,
    iot_device_repo: FakeIotDeviceRepository,
    sensor_repo: FakeDeviceSensorRepository,
    relay_repo: FakeDeviceRelayRepository,
    scheduler_repo: FakeDeviceSchedulerRepository,
    mqtt_publisher: FakeMqttPublisher,
) -> AgentServicesScopeFactory:
    @asynccontextmanager
    async def _scope() -> AsyncIterator[AgentServicesBundle]:
        notification_service = NotificationService(
            notification_repo=notification_repo,
            device_repo=device_repo,
            user_repo=user_repo,
            fcm_push=fcm_push,
        )
        device_service = DeviceService(device_repo=device_repo, user_repo=user_repo)
        user_service = UserService(
            user_repo=user_repo,
            token_repo=token_repo,
            notification_service=notification_service,
        )
        auth_service = AuthService(
            settings=test_settings,
            user_repo=user_repo,
            token_repo=token_repo,
            otp_store=otp_store,
            otp_sender=otp_sender,
            notification_service=notification_service,
        )
        iot_service = IotDeviceService(
            feature_repo=feature_repo,
            device_repo=iot_device_repo,
            sensor_repo=sensor_repo,
            relay_repo=relay_repo,
            scheduler_repo=scheduler_repo,
            mqtt_publisher=mqtt_publisher,
        )
        yield AgentServicesBundle(
            iot_service=iot_service,
            user_service=user_service,
            notification_service=notification_service,
            device_service=device_service,
            auth_service=auth_service,
        )

    return _scope


@pytest.fixture
def agent_executor(
    test_settings: Settings,
    agent_services_scope: AgentServicesScopeFactory,
) -> NativeAgentActionExecutor:
    return NativeAgentActionExecutor(
        services_scope=agent_services_scope,
        tz=ZoneInfo(test_settings.agent_timezone),
    )


@pytest.fixture
def agent_chat_model() -> FakeScriptedChatModel:
    return FakeScriptedChatModel(
        turns=[[AIMessageChunk(content="Halo, saya Sera! Ada yang bisa saya bantu?")]]
    )


@pytest.fixture
def rag_retriever() -> FakeCultivationRetriever:
    return FakeCultivationRetriever()


@pytest.fixture
def agent_chat_service(
    test_settings: Settings,
    agent_history_repo: FakeChatHistoryRepository,
    agent_event_bus: FakeAgentEventBus,
    agent_run_lock: FakeAgentRunLock,
    agent_approval_store: FakePendingApprovalStore,
    agent_executor: NativeAgentActionExecutor,
    agent_services_scope: AgentServicesScopeFactory,
    rag_retriever: FakeCultivationRetriever,
    agent_chat_model: FakeScriptedChatModel,
) -> AgentChatService:
    runner = NativeLangChainAgentRunner(
        settings=test_settings,
        services_scope=agent_services_scope,
        approvals=agent_approval_store,
        executor=agent_executor,
        rag_retriever=rag_retriever,
        llm=agent_chat_model,  # type: ignore[arg-type]
    )
    return AgentChatService(
        history=agent_history_repo,
        events=agent_event_bus,
        locks=agent_run_lock,
        approvals=agent_approval_store,
        executor=agent_executor,
        runner=runner,
        settings=test_settings,
    )


@pytest.fixture
def app(
    test_settings: Settings,
    user_repo: FakeUserRepository,
    token_repo: FakeTokenRepository,
    otp_store: FakeOtpStore,
    otp_sender: FakeOtpSender,
    notification_repo: FakeNotificationRepository,
    device_repo: FakeDeviceRepository,
    fcm_push: FakeFcmPushService,
    feature_repo: FakeDeviceFeatureRepository,
    iot_device_repo: FakeIotDeviceRepository,
    sensor_repo: FakeDeviceSensorRepository,
    relay_repo: FakeDeviceRelayRepository,
    scheduler_repo: FakeDeviceSchedulerRepository,
    mqtt_publisher: FakeMqttPublisher,
    mqtt_broadcaster: MqttBroadcaster,
    agent_event_bus: FakeAgentEventBus,
    agent_chat_service: AgentChatService,
) -> Iterator[FastAPI]:
    """Create a fresh FastAPI app wired to test fakes and clean overrides after each test."""
    application = create_app(settings=test_settings)
    application.dependency_overrides[get_user_repository] = lambda: user_repo
    application.dependency_overrides[get_token_repository] = lambda: token_repo
    application.dependency_overrides[get_otp_store] = lambda: otp_store
    application.dependency_overrides[get_otp_sender] = lambda: otp_sender
    application.dependency_overrides[get_notification_repository] = lambda: notification_repo
    application.dependency_overrides[get_device_repository] = lambda: device_repo
    application.dependency_overrides[get_fcm_push] = lambda: fcm_push
    application.dependency_overrides[get_device_feature_repository] = lambda: feature_repo
    application.dependency_overrides[get_iot_device_repository] = lambda: iot_device_repo
    application.dependency_overrides[get_device_sensor_repository] = lambda: sensor_repo
    application.dependency_overrides[get_device_relay_repository] = lambda: relay_repo
    application.dependency_overrides[get_device_scheduler_repository] = lambda: scheduler_repo
    application.dependency_overrides[get_mqtt_publisher] = lambda: mqtt_publisher
    application.dependency_overrides[get_mqtt_broadcaster] = lambda: mqtt_broadcaster
    application.dependency_overrides[get_agent_event_bus] = lambda: agent_event_bus
    application.dependency_overrides[get_agent_chat_service] = lambda: agent_chat_service
    try:
        yield application
    finally:
        application.dependency_overrides.clear()


@pytest.fixture
async def client(app: FastAPI) -> AsyncIterator[httpx.AsyncClient]:
    """Provide an async HTTPX client wired directly to the ASGI app."""
    transport = httpx.ASGITransport(app=app)
    async with httpx.AsyncClient(transport=transport, base_url="http://testserver") as async_client:
        yield async_client


@pytest.fixture
async def active_user(user_repo: FakeUserRepository) -> UserRecord:
    """Seed an active standard user in the fake repository."""
    now = datetime.now(UTC)
    return await user_repo.create(
        UserRecord(
            id=generate_uuid7(),
            first_name="Budi",
            last_name="Santoso",
            email="budi@example.com",
            password_hash=hash_password("secret123"),
            gender=GenderUsers.MALE,
            birthday=datetime(2000, 1, 1, tzinfo=UTC),
            phone_number="08123456789",
            address="Bogor",
            role=RoleUsers.USER,
            status=StatusUsers.ACTIVE,
            created_at=now,
            updated_at=now,
        )
    )


@pytest.fixture
async def admin_user(user_repo: FakeUserRepository) -> UserRecord:
    """Seed an active admin user in the fake repository."""
    now = datetime.now(UTC)
    return await user_repo.create(
        UserRecord(
            id=generate_uuid7(),
            first_name="Admin",
            last_name="Agro",
            email="admin@example.com",
            password_hash=hash_password("admin123"),
            gender=GenderUsers.MALE,
            birthday=datetime(1995, 5, 5, tzinfo=UTC),
            phone_number="08111111111",
            address="IPB",
            role=RoleUsers.ADMIN,
            status=StatusUsers.ACTIVE,
            created_at=now,
            updated_at=now,
        )
    )


@pytest.fixture
def user_auth_headers(active_user: UserRecord, test_settings: Settings) -> dict[str, str]:
    """Build Bearer Authorization headers for the seeded standard user."""
    token = create_access_token(
        user_id=active_user.id,
        email=active_user.email,
        role=active_user.role,
        settings=test_settings,
    )
    return {"Authorization": f"Bearer {token}"}


@pytest.fixture
def admin_auth_headers(admin_user: UserRecord, test_settings: Settings) -> dict[str, str]:
    """Build Bearer Authorization headers for the seeded admin user."""
    token = create_access_token(
        user_id=admin_user.id,
        email=admin_user.email,
        role=admin_user.role,
        settings=test_settings,
    )
    return {"Authorization": f"Bearer {token}"}
