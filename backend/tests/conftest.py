from collections.abc import AsyncIterator, Iterator
from datetime import UTC, datetime

import httpx
import pytest
from fastapi import FastAPI

from app.config import Settings
from app.dependencies import (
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
from app.utils.security import create_access_token, hash_password
from app.utils.uuid import generate_uuid7
from app.workers.mqtt import MqttBroadcaster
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
