from typing import Annotated

from fastapi import Depends

from app.dependencies import get_health_service
from app.domain.health import HealthServiceProtocol
from app.models.health import HealthResponse


async def health_check_handler(
    health_service: Annotated[HealthServiceProtocol, Depends(get_health_service)],
) -> HealthResponse:
    """Handle HTTP health check requests."""
    return await health_service.get_health()
