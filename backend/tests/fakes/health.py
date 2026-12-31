from app.models.health import HealthResponse


class FakeHealthService:
    """Fake implementation of HealthServiceProtocol for testing."""

    def __init__(self, response: HealthResponse | None = None) -> None:
        self._response = response or HealthResponse(
            status="degraded",
            app_name="Test Serakarsa API",
            environment="test",
        )

    async def get_health(self) -> HealthResponse:
        return self._response
