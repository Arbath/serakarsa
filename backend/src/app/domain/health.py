from typing import Protocol

from app.models.health import HealthResponse


class HealthServiceProtocol(Protocol):
    """Contract for application health status checks."""

    async def get_health(self) -> HealthResponse: ...
