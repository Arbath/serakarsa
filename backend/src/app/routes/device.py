from typing import Any

from fastapi import APIRouter, status

from app.handlers.device import (
    delete_device_handler,
    get_device_handler,
    list_devices_handler,
    register_device_handler,
)
from app.models.common import WebResponse
from app.models.device import DeviceUser

router = APIRouter(prefix="/api/user", tags=["Device"])

_ERROR_MODEL = WebResponse[None]


def _err(description: str) -> dict[str, Any]:
    return {"model": _ERROR_MODEL, "description": description}


router.add_api_route(
    "/devices",
    list_devices_handler,
    methods=["GET"],
    response_model=WebResponse[list[DeviceUser]],
    summary="List the current user's devices",
    description="Returns all FCM devices registered by the authenticated user.",
    responses={
        200: {"model": WebResponse[list[DeviceUser]], "description": "User devices"},
        401: _err("Missing, invalid, or expired Bearer token"),
    },
)
router.add_api_route(
    "/devices",
    register_device_handler,
    methods=["POST"],
    status_code=status.HTTP_201_CREATED,
    response_model=WebResponse[DeviceUser],
    summary="Register a device",
    description=(
        "Registers an FCM token for the current user. If the same `fcm_token` already exists, "
        "it is reassigned to the current user and its metadata is updated."
    ),
    responses={
        201: {"model": WebResponse[DeviceUser], "description": "Device registered"},
        400: _err("User ID not found"),
        401: _err("Missing, invalid, or expired Bearer token"),
        422: _err("Request body failed schema validation"),
    },
)
router.add_api_route(
    "/device/{device_id}",
    get_device_handler,
    methods=["GET"],
    response_model=WebResponse[DeviceUser],
    summary="Get a device",
    description="Only the owner can view the device.",
    responses={
        200: {"model": WebResponse[DeviceUser], "description": "Device detail"},
        400: _err("Invalid `device_id` UUID path parameter"),
        401: _err("Missing, invalid, or expired Bearer token"),
        403: _err("Cannot view another user's device"),
        404: _err("Device not found"),
    },
)
router.add_api_route(
    "/device/{device_id}",
    delete_device_handler,
    methods=["DELETE"],
    response_model=WebResponse[DeviceUser],
    summary="Delete a device",
    description="Only the owner can delete the device.",
    responses={
        200: {"model": WebResponse[DeviceUser], "description": "Deleted device"},
        400: _err("Invalid `device_id` UUID path parameter"),
        401: _err("Missing, invalid, or expired Bearer token"),
        403: _err("Cannot delete another user's device"),
        404: _err("Device not found"),
    },
)
