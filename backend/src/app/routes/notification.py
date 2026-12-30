from typing import Any

from fastapi import APIRouter, status

from app.handlers.notification import (
    broadcast_topic_notification_handler,
    create_user_notification_handler,
    delete_notification_handler,
    get_notification_handler,
    list_notifications_handler,
    mark_all_notifications_read_handler,
    mark_notification_read_handler,
)
from app.models.common import WebResponse
from app.models.notification import Notification

router = APIRouter(prefix="/api/user", tags=["Notification"])

_ERROR_MODEL = WebResponse[None]


def _err(description: str) -> dict[str, Any]:
    return {"model": _ERROR_MODEL, "description": description}


router.add_api_route(
    "/notifications",
    list_notifications_handler,
    methods=["GET"],
    response_model=WebResponse[list[Notification]],
    summary="List the current user's notifications",
    description=(
        "Returns the authenticated user's notifications newest first.\n\n"
        "**Automatic system notifications (also pushed via Google FCM to all registered "
        "devices):**\n"
        "- `login_alert`: active user login (`data.event_at`)\n"
        "- `password_reset`: password reset via OTP or admin (`data.event_at`, `data.source`)\n\n"
        "Custom/broadcast notifications may use any `type` (e.g. `promo`)."
    ),
    responses={
        200: {"model": WebResponse[list[Notification]], "description": "User notifications"},
        401: _err("Missing, invalid, or expired Bearer token"),
    },
)
router.add_api_route(
    "/notifications",
    broadcast_topic_notification_handler,
    methods=["POST"],
    status_code=status.HTTP_201_CREATED,
    response_model=WebResponse[str],
    summary="Broadcast a notification to an FCM topic (admin only)",
    description=(
        "Requires `admin` role. Sends a push notification to the specified FCM `topic` "
        "using Google's Firebase Admin SDK (`token` is ignored) and persists the notification "
        "in every user's history."
    ),
    responses={
        201: {"model": WebResponse[str], "description": "Notification broadcast sent"},
        400: _err("Missing required `topic` field"),
        401: _err("Missing, invalid, or expired Bearer token"),
        403: _err("Admin role required"),
        422: _err("Request body failed schema validation"),
    },
)
router.add_api_route(
    "/notifications/read-all",
    mark_all_notifications_read_handler,
    methods=["PATCH"],
    response_model=WebResponse[None],
    summary="Mark all notifications as read",
    description="Marks every unread notification of the authenticated user as read.",
    responses={
        200: {"model": WebResponse[None], "description": "All notifications marked as read"},
        401: _err("Missing, invalid, or expired Bearer token"),
    },
)
router.add_api_route(
    "/notification/{notif_id}",
    get_notification_handler,
    methods=["GET"],
    response_model=WebResponse[Notification],
    summary="Get a notification",
    description="Only the owner can view the notification. Viewing marks it as read.",
    responses={
        200: {"model": WebResponse[Notification], "description": "Notification detail"},
        400: _err("Invalid `notif_id` UUID path parameter"),
        401: _err("Missing, invalid, or expired Bearer token"),
        403: _err("Cannot view another user's notification"),
        404: _err("Notification not found"),
    },
)
router.add_api_route(
    "/notification/{notif_id}",
    delete_notification_handler,
    methods=["DELETE"],
    response_model=WebResponse[Notification],
    summary="Delete a notification (owner only)",
    description="Deletes the notification if it belongs to the authenticated user.",
    responses={
        200: {"model": WebResponse[Notification], "description": "Deleted notification"},
        400: _err("Invalid `notif_id` UUID path parameter"),
        401: _err("Missing, invalid, or expired Bearer token"),
        403: _err("Only the notification owner can delete it"),
        404: _err("Notification not found"),
    },
)
router.add_api_route(
    "/notification/{notif_id}/read",
    mark_notification_read_handler,
    methods=["PATCH"],
    response_model=WebResponse[Notification],
    summary="Mark a notification as read",
    description="Marks a single notification as read if it belongs to the authenticated user.",
    responses={
        200: {"model": WebResponse[Notification], "description": "Notification marked as read"},
        400: _err("Invalid `notif_id` UUID path parameter"),
        401: _err("Missing, invalid, or expired Bearer token"),
        403: _err("Cannot modify another user's notification"),
        404: _err("Notification not found"),
    },
)
router.add_api_route(
    "/{user_id}/notification",
    create_user_notification_handler,
    methods=["POST"],
    status_code=status.HTTP_201_CREATED,
    response_model=WebResponse[Notification],
    summary="Create a notification for a user (admin only)",
    description=(
        "Requires `admin` role. Persists the notification for the target user and pushes it "
        "via Google FCM to the explicit `token` or all registered devices of that user."
    ),
    responses={
        201: {"model": WebResponse[Notification], "description": "Notification created"},
        400: _err("Invalid `user_id` UUID path parameter"),
        401: _err("Missing, invalid, or expired Bearer token"),
        403: _err("Admin role required"),
        404: _err("User not found"),
        422: _err("Request body failed schema validation"),
    },
)
