from pydantic import BaseModel

from app.models.enums import ResponseCode


class PaginationMeta(BaseModel):
    """Pagination metadata returned on paginated list responses."""

    current_page: int
    limit_page: int
    total_items: int
    total_pages: int


class WebResponse[T](BaseModel):
    """Standard JSON response envelope used by all endpoints."""

    success: bool
    status: int
    code: ResponseCode | None = ResponseCode.SUCCESS
    message: str
    path: str
    timestamp: str
    errors: dict[str, object] | list[object] | str | None = None
    meta: PaginationMeta | None = None
    data: T | None = None
