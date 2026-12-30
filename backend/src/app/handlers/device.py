from typing import Annotated
from uuid import UUID

from fastapi import Depends, Request, status
from fastapi.responses import JSONResponse

from app.dependencies import get_current_user, get_device_service
from app.domain.device import DeviceServiceProtocol
from app.models.auth import AuthenticatedUser
from app.models.device import CreateDeviceUser
from app.models.enums import ResponseCode
from app.utils.response import build_response


async def list_devices_handler(
    request: Request,
    current_user: Annotated[AuthenticatedUser, Depends(get_current_user)],
    device_service: Annotated[DeviceServiceProtocol, Depends(get_device_service)],
) -> JSONResponse:
    """List all FCM devices registered by the authenticated user."""
    devices = await device_service.list_devices(current_user.user_id)
    return build_response(
        request,
        status_code=status.HTTP_200_OK,
        code=ResponseCode.SUCCESS,
        message="List semua device user",
        data=devices,
    )


async def register_device_handler(
    request: Request,
    payload: CreateDeviceUser,
    current_user: Annotated[AuthenticatedUser, Depends(get_current_user)],
    device_service: Annotated[DeviceServiceProtocol, Depends(get_device_service)],
) -> JSONResponse:
    """Register or reassign an FCM device token for the authenticated user."""
    device = await device_service.register_device(current_user.user_id, payload)
    return build_response(
        request,
        status_code=status.HTTP_201_CREATED,
        code=ResponseCode.SUCCESS,
        message=f"Device '{device.id}' berhasil ditambahkan!",
        data=device,
    )


async def get_device_handler(
    request: Request,
    device_id: UUID,
    current_user: Annotated[AuthenticatedUser, Depends(get_current_user)],
    device_service: Annotated[DeviceServiceProtocol, Depends(get_device_service)],
) -> JSONResponse:
    """Retrieve a single device by UUID (owner only)."""
    device = await device_service.get_device(device_id, current_user.user_id)
    return build_response(
        request,
        status_code=status.HTTP_200_OK,
        code=ResponseCode.SUCCESS,
        message="Detail device",
        data=device,
    )


async def delete_device_handler(
    request: Request,
    device_id: UUID,
    current_user: Annotated[AuthenticatedUser, Depends(get_current_user)],
    device_service: Annotated[DeviceServiceProtocol, Depends(get_device_service)],
) -> JSONResponse:
    """Delete a registered device by UUID (owner only)."""
    deleted = await device_service.delete_device(device_id, current_user.user_id)
    return build_response(
        request,
        status_code=status.HTTP_200_OK,
        code=ResponseCode.SUCCESS,
        message=f"Device '{deleted.id}' berhasil dihapus!",
        data=deleted,
    )
