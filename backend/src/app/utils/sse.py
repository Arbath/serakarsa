SSE_HEADERS = {
    "Cache-Control": "no-cache, no-transform",
    "Connection": "keep-alive",
    "X-Accel-Buffering": "no",
}
SSE_KEEPALIVE = ": keepalive\n\n"
SSE_RETRY = "retry: 3000\n\n"


def format_sse(*, data: str, event: str | None = None, event_id: int | None = None) -> str:
    """Format an SSE frame with optional event name and numeric event ID."""
    lines: list[str] = []
    if event_id is not None:
        lines.append(f"id: {event_id}")
    if event:
        lines.append(f"event: {event}")
    lines.extend(f"data: {line}" for line in (data.splitlines() or [""]))
    return "\n".join(lines) + "\n\n"
