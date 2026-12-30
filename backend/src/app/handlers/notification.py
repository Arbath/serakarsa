from typing import Annotated
from uuid import UUID

from fastapi import Depends, Request, status
from fastapi.responses import JSONResponse

from app.dependencies import get_current_user, get_notification_service, require_admin
from app.domain.notification import NotificationServiceProtocol
from app.models.auth import AuthenticatedUser
from app.models.enums import ResponseCode
from app.models.notification import FcmMessage
from app.utils.response import build_response


async def list_notifications_handler(
    request: Request,
    current_user: Annotated[AuthenticatedUser, Depends(get_current_user)],
    notification_service: Annotated[NotificationServiceProtocol, Depends(get_notification_service)],
) -> JSONResponse:
    """List the authenticated user's notifications newest first."""
    notifications = await notification_service.list_notifications(current_user.user_id)
    return build_response(
        request,
        status_code=status.HTTP_200_OK,
        code=ResponseCode.SUCCESS,
        message="List semua notifikasi user",
        data=notifications,
    )


async def broadcast_topic_notification_handler(
    request: Request,
    payload: FcmMessage,
    _admin: Annotated[AuthenticatedUser, Depends(require_admin)],
    notification_service: Annotated[NotificationServiceProtocol, Depends(get_notification_service)],
) -> JSONResponse:
    """Broadcast a notification to an FCM topic and store it for all users (admin only)."""
    summary = await notification_service.broadcast_topic_notification(payload)
    return build_response(
        request,
        status_code=status.HTTP_201_CREATED,
        code=ResponseCode.SUCCESS,
        message="Notifikasi topic berhasil dikirim!",
        data=summary,
    )


async def mark_all_notifications_read_handler(
    request: Request,
    current_user: Annotated[AuthenticatedUser, Depends(get_current_user)],
    notification_service: Annotated[NotificationServiceProtocol, Depends(get_notification_service)],
) -> JSONResponse:
    """Mark all notifications of the authenticated user as read."""
    await notification_service.mark_all_as_read(current_user.user_id)
    return build_response(
        request,
        status_code=status.HTTP_200_OK,
        code=ResponseCode.SUCCESS,
        message=(f"Semua notifikasi user '{current_user.user_id}' berhasil ditandai sudah dibaca!"),
        data=None,
    )


async def get_notification_handler(
    request: Request,
    notif_id: UUID,
    current_user: Annotated[AuthenticatedUser, Depends(get_current_user)],
    notification_service: Annotated[NotificationServiceProtocol, Depends(get_notification_service)],
) -> JSONResponse:
    """Retrieve a single notification and mark it as read (owner only)."""
    notification = await notification_service.get_notification(notif_id, current_user.user_id)
    return build_response(
        request,
        status_code=status.HTTP_200_OK,
        code=ResponseCode.SUCCESS,
        message="Detail notifikasi",
        data=notification,
    )


async def delete_notification_handler(
    request: Request,
    notif_id: UUID,
    current_user: Annotated[AuthenticatedUser, Depends(get_current_user)],
    notification_service: Annotated[NotificationServiceProtocol, Depends(get_notification_service)],
) -> JSONResponse:
    """Delete a notification (owner only)."""
    deleted = await notification_service.delete_notification(notif_id, current_user.user_id)
    return build_response(
        request,
        status_code=status.HTTP_200_OK,
        code=ResponseCode.SUCCESS,
        message=f"Notifikasi '{deleted.id}' berhasil dihapus!",
        data=deleted,
    )


async def mark_notification_read_handler(
    request: Request,
    notif_id: UUID,
    current_user: Annotated[AuthenticatedUser, Depends(get_current_user)],
    notification_service: Annotated[NotificationServiceProtocol, Depends(get_notification_service)],
) -> JSONResponse:
    """Mark a single notification as read (owner only)."""
    updated = await notification_service.mark_as_read(notif_id, current_user.user_id)
    return build_response(
        request,
        status_code=status.HTTP_200_OK,
        code=ResponseCode.SUCCESS,
        message="Notifikasi ditandai sudah dibaca",
        data=updated,
    )


async def create_user_notification_handler(
    request: Request,
    user_id: UUID,
    payload: FcmMessage,
    _admin: Annotated[AuthenticatedUser, Depends(require_admin)],
    notification_service: Annotated[NotificationServiceProtocol, Depends(get_notification_service)],
) -> JSONResponse:
    """Create a notification for a specific user and push via FCM (admin only)."""
    created = await notification_service.create_user_notification(user_id, payload)
    return build_response(
        request,
        status_code=status.HTTP_201_CREATED,
        code=ResponseCode.SUCCESS,
        message="Notifikasi berhasil dibuat!",
        data=created,
    )
