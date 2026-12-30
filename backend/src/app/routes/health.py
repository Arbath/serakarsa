from fastapi import APIRouter

from app.handlers.health import health_check_handler
from app.models.health import HealthResponse

router = APIRouter(tags=["Health"])
router.add_api_route(
    "/health",
    health_check_handler,
    methods=["GET"],
    response_model=HealthResponse,
    summary="Health check",
)
