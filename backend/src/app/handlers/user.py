from typing import Annotated
from uuid import UUID

from fastapi import Depends, Request, status
from fastapi.responses import JSONResponse

from app.dependencies import get_current_user, get_user_service, require_admin
from app.domain.user import UserServiceProtocol
from app.models.auth import AuthenticatedUser
from app.models.enums import ResponseCode
from app.models.user import UpdateUserReq, UserReq, UserUpdate
from app.utils.response import build_response


async def get_me_handler(
    request: Request,
    current_user: Annotated[AuthenticatedUser, Depends(get_current_user)],
    user_service: Annotated[UserServiceProtocol, Depends(get_user_service)],
) -> JSONResponse:
    """Return the authenticated user's profile."""
    profile = await user_service.get_profile(current_user.user_id)
    return build_response(
        request,
        status_code=status.HTTP_200_OK,
        code=ResponseCode.SUCCESS,
        message="Success",
        data=profile,
    )


async def update_me_handler(
    request: Request,
    payload: UpdateUserReq,
    current_user: Annotated[AuthenticatedUser, Depends(get_current_user)],
    user_service: Annotated[UserServiceProtocol, Depends(get_user_service)],
) -> JSONResponse:
    """Partially update the authenticated user's profile."""
    profile = await user_service.update_profile(current_user.user_id, payload)
    return build_response(
        request,
        status_code=status.HTTP_200_OK,
        code=ResponseCode.SUCCESS,
        message="Success",
        data=profile,
    )


async def list_users_handler(
    request: Request,
    _admin: Annotated[AuthenticatedUser, Depends(require_admin)],
    user_service: Annotated[UserServiceProtocol, Depends(get_user_service)],
) -> JSONResponse:
    """List all users (admin only)."""
    users = await user_service.list_users()
    return build_response(
        request,
        status_code=status.HTTP_200_OK,
        code=ResponseCode.SUCCESS,
        message="List semua users",
        data=users,
    )


async def create_user_handler(
    request: Request,
    payload: UserReq,
    _admin: Annotated[AuthenticatedUser, Depends(require_admin)],
    user_service: Annotated[UserServiceProtocol, Depends(get_user_service)],
) -> JSONResponse:
    """Create a user with initial password equal to their email (admin only)."""
    user = await user_service.create_user(payload)
    return build_response(
        request,
        status_code=status.HTTP_201_CREATED,
        code=ResponseCode.SUCCESS,
        message=(f"User '{user.email}' dengan password '{user.email}' berhasil ditambahkan!"),
        data=user,
    )


async def get_user_by_id_handler(
    request: Request,
    user_id: UUID,
    _admin: Annotated[AuthenticatedUser, Depends(require_admin)],
    user_service: Annotated[UserServiceProtocol, Depends(get_user_service)],
) -> JSONResponse:
    """Retrieve a user by UUID (admin only)."""
    user = await user_service.get_user_by_id(user_id)
    return build_response(
        request,
        status_code=status.HTTP_200_OK,
        code=ResponseCode.SUCCESS,
        message="Success",
        data=user,
    )


async def update_user_handler(
    request: Request,
    user_id: UUID,
    payload: UserUpdate,
    _admin: Annotated[AuthenticatedUser, Depends(require_admin)],
    user_service: Annotated[UserServiceProtocol, Depends(get_user_service)],
) -> JSONResponse:
    """Update a user by UUID (admin only)."""
    user = await user_service.update_user(user_id, payload)
    return build_response(
        request,
        status_code=status.HTTP_200_OK,
        code=ResponseCode.SUCCESS,
        message=f"User '{user.id}' berhasil diperbarui!",
        data=user,
    )


async def delete_user_handler(
    request: Request,
    user_id: UUID,
    _admin: Annotated[AuthenticatedUser, Depends(require_admin)],
    user_service: Annotated[UserServiceProtocol, Depends(get_user_service)],
) -> JSONResponse:
    """Delete a user by UUID (admin only)."""
    user = await user_service.delete_user(user_id)
    return build_response(
        request,
        status_code=status.HTTP_200_OK,
        code=ResponseCode.SUCCESS,
        message=f"User '{user.id}' berhasil dihapus!",
        data=user,
    )


async def reset_user_password_handler(
    request: Request,
    user_id: UUID,
    _admin: Annotated[AuthenticatedUser, Depends(require_admin)],
    user_service: Annotated[UserServiceProtocol, Depends(get_user_service)],
) -> JSONResponse:
    """Reset a user's password to their email address (admin only)."""
    user = await user_service.reset_user_password(user_id)
    return build_response(
        request,
        status_code=status.HTTP_200_OK,
        code=ResponseCode.SUCCESS,
        message=(f"Password '{user.email}' berhasil diperbarui dengan password '{user.email}'"),
        data=user,
    )
