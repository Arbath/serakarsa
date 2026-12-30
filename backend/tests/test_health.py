import httpx
from fastapi import FastAPI

from app.config import Settings
from app.dependencies import get_health_service
from app.models.health import HealthResponse
from app.services.health import HealthService
from tests.fakes.health import FakeHealthService


async def test_health_service_returns_ok_status(test_settings: Settings) -> None:
    service = HealthService(settings=test_settings)

    result = await service.get_health()

    assert result == HealthResponse(
        status="ok",
        app_name="AgroAgent Test API",
        environment="test",
    )


async def test_health_endpoint_returns_ok(client: httpx.AsyncClient) -> None:
    response = await client.get("/health")

    assert response.status_code == 200
    assert response.json() == {
        "status": "ok",
        "app_name": "AgroAgent Test API",
        "environment": "test",
    }


async def test_health_endpoint_respects_dependency_override(
    app: FastAPI,
    client: httpx.AsyncClient,
) -> None:
    app.dependency_overrides[get_health_service] = lambda: FakeHealthService()

    response = await client.get("/health")

    assert response.status_code == 200
    assert response.json() == {
        "status": "degraded",
        "app_name": "Test AgroAgent API",
        "environment": "test",
    }


async def test_unknown_route_returns_404_envelope(client: httpx.AsyncClient) -> None:
    response = await client.get("/does-not-exist")

    assert response.status_code == 404
    body = response.json()
    assert body["success"] is False
    assert body["status"] == 404
    assert body["code"] == "NOT_FOUND"
    assert body["path"] == "/does-not-exist"
    assert body["data"] is None
