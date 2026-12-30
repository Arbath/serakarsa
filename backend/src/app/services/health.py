from app.config import Settings
from app.models.health import HealthResponse


class HealthService:
    """Service responsible for reporting application health status."""

    def __init__(self, settings: Settings) -> None:
        self._settings = settings

    async def get_health(self) -> HealthResponse:
        return HealthResponse(
            status="ok",
            app_name=self._settings.app_name,
            environment=self._settings.app_env,
        )
