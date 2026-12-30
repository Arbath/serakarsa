from collections.abc import Sequence
from datetime import UTC, datetime
from typing import Any

from fastapi import Request
from fastapi.encoders import jsonable_encoder
from fastapi.responses import JSONResponse

from app.models.common import PaginationMeta, WebResponse
from app.models.enums import ResponseCode


def utc_timestamp() -> str:
    """Return the current UTC timestamp formatted in ISO-8601 with `Z` suffix."""
    return datetime.now(UTC).isoformat().replace("+00:00", "Z")


def build_response(
    request: Request,
    *,
    status_code: int = 200,
    code: ResponseCode | None = ResponseCode.SUCCESS,
    message: str = "Success",
    data: Any = None,
    errors: dict[str, object] | list[object] | str | None = None,
    meta: PaginationMeta | None = None,
    success: bool | None = None,
) -> JSONResponse:
    """Construct a JSONResponse wrapped in the standard WebResponse envelope."""
    is_success = (200 <= status_code < 400) if success is None else success
    envelope = WebResponse[Any](
        success=is_success,
        status=status_code,
        code=code,
        message=message,
        path=request.url.path,
        timestamp=utc_timestamp(),
        errors=errors,
        meta=meta,
        data=data,
    )
    return JSONResponse(
        status_code=status_code,
        content=jsonable_encoder(envelope),
    )


def format_validation_errors(raw_errors: Sequence[Any]) -> dict[str, object] | None:
    """Convert FastAPI/Pydantic validation errors into the OpenAPI error payload."""
    if not raw_errors:
        return None
    first = raw_errors[0]
    if not isinstance(first, dict):
        return {"reason": str(first)}
    loc = first.get("loc", ())
    field_parts = [str(part) for part in loc if part not in ("body", "query", "path")]
    field = ".".join(field_parts) if field_parts else "body"
    return {
        "field": field,
        "reason": str(first.get("msg", "Validation error")),
        "expected": {field: str(first.get("type", "valid"))},
        "received": first.get("input"),
    }
