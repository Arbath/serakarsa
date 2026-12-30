from typing import Any

from fastapi import APIRouter, status

from app.handlers.user import (
    create_user_handler,
    delete_user_handler,
    get_me_handler,
    get_user_by_id_handler,
    list_users_handler,
    reset_user_password_handler,
    update_me_handler,
    update_user_handler,
)
from app.models.common import WebResponse
from app.models.user import User, UserRes

router = APIRouter(prefix="/api/user", tags=["User"])

_ERROR_MODEL = WebResponse[None]


def _err(description: str) -> dict[str, Any]:
    return {"model": _ERROR_MODEL, "description": description}


router.add_api_route(
    "/me",
    get_me_handler,
    methods=["GET"],
    response_model=WebResponse[UserRes],
    summary="Get the current user's profile",
    description="Returns the profile of the authenticated user.",
    responses={
        200: {"model": WebResponse[UserRes], "description": "User profile"},
        401: _err("Missing, invalid, or expired Bearer token"),
        404: _err("User profile not found"),
    },
)
router.add_api_route(
    "/me",
    update_me_handler,
    methods=["PATCH"],
    response_model=WebResponse[UserRes],
    summary="Update the current user's profile",
    description=(
        "Partially updates the authenticated user's profile. Omitted fields remain unchanged."
    ),
    responses={
        200: {"model": WebResponse[UserRes], "description": "Updated user profile"},
        400: _err("Email already exists"),
        401: _err("Missing, invalid, or expired Bearer token"),
        404: _err("User profile not found"),
        422: _err("Request body failed schema validation"),
    },
)
router.add_api_route(
    "",
    list_users_handler,
    methods=["GET"],
    response_model=WebResponse[list[User]],
    summary="List all users (admin only)",
    description="Returns all users ordered by creation time descending. Requires `admin` role.",
    responses={
        200: {"model": WebResponse[list[User]], "description": "List of all users"},
        401: _err("Missing, invalid, or expired Bearer token"),
        403: _err("Admin role required"),
    },
)
router.add_api_route(
    "",
    create_user_handler,
    methods=["POST"],
    status_code=status.HTTP_201_CREATED,
    response_model=WebResponse[User],
    summary="Create a user (admin only)",
    description=(
        "Creates a user with an initial password equal to their email. Requires `admin` role."
    ),
    responses={
        201: {"model": WebResponse[User], "description": "User created"},
        400: _err("Email already registered"),
        401: _err("Missing, invalid, or expired Bearer token"),
        403: _err("Admin role required"),
        422: _err("Request body failed schema validation"),
    },
)
router.add_api_route(
    "/{user_id}",
    get_user_by_id_handler,
    methods=["GET"],
    response_model=WebResponse[User],
    summary="Get a user by ID (admin only)",
    description="Retrieves a single user by UUID. Requires `admin` role.",
    responses={
        200: {"model": WebResponse[User], "description": "User details"},
        400: _err("Invalid `user_id` UUID path parameter"),
        401: _err("Missing, invalid, or expired Bearer token"),
        403: _err("Admin role required"),
        404: _err("User not found"),
    },
)
router.add_api_route(
    "/{user_id}",
    update_user_handler,
    methods=["PATCH"],
    response_model=WebResponse[User],
    summary="Update a user (admin only)",
    description="Updates a user by UUID. Requires `admin` role.",
    responses={
        200: {"model": WebResponse[User], "description": "Updated user"},
        400: _err("Invalid UUID or email already registered"),
        401: _err("Missing, invalid, or expired Bearer token"),
        403: _err("Admin role required"),
        404: _err("User not found"),
        422: _err("Request body failed schema validation"),
    },
)
router.add_api_route(
    "/{user_id}",
    delete_user_handler,
    methods=["DELETE"],
    response_model=WebResponse[User],
    summary="Delete a user (admin only)",
    description=(
        "Deletes a user by UUID and returns the deleted user summary. Requires `admin` role."
    ),
    responses={
        200: {"model": WebResponse[User], "description": "Deleted user"},
        400: _err("Invalid `user_id` UUID path parameter"),
        401: _err("Missing, invalid, or expired Bearer token"),
        403: _err("Admin role required"),
        404: _err("User not found"),
    },
)
router.add_api_route(
    "/{user_id}/reset-password",
    reset_user_password_handler,
    methods=["POST"],
    response_model=WebResponse[User],
    summary="Reset a user's password (admin only)",
    description=(
        "Resets the user's password to their email address and revokes active refresh tokens. "
        "Requires `admin` role."
    ),
    responses={
        200: {"model": WebResponse[User], "description": "Password reset"},
        400: _err("Invalid `user_id` UUID path parameter"),
        401: _err("Missing, invalid, or expired Bearer token"),
        403: _err("Admin role required"),
        404: _err("User not found"),
    },
)
