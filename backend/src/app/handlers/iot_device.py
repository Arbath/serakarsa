from typing import Annotated
from uuid import UUID

from fastapi import Depends, Request, Response, WebSocket, status
from fastapi.responses import JSONResponse, StreamingResponse

from app.dependencies import (
    get_auth_service,
    get_current_user,
    get_current_user_stream,
    get_iot_device_service,
    get_mqtt_broadcaster,
    get_mqtt_publisher,
    require_admin,
)
from app.domain.auth import AuthServiceProtocol
from app.domain.exceptions import AppError, UnauthorizedError
from app.domain.iot_device import (
    IotDeviceServiceProtocol,
    MqttBroadcasterProtocol,
    MqttPublisherProtocol,
)
from app.models.auth import AuthenticatedUser
from app.models.enums import ResponseCode
from app.models.iot_device import (
    DeviceFeatureCreate,
    DeviceFeatureUpdate,
    DeviceRelayCommand,
    DeviceRelayCreate,
    DeviceRelaySchedulerCreate,
    DeviceRelaySchedulerUpdate,
    DeviceRelayUpdate,
    DeviceSensorCreate,
    DeviceSensorUpdate,
    IotDeviceCreate,
    IotDeviceUpdate,
)
from app.utils.response import build_response
from app.workers.mqtt_stream import handle_ws_mqtt_forwarder, sse_mqtt_event_stream


def _extract_ws_token(websocket: WebSocket) -> str:
    auth_header = websocket.headers.get("authorization", "")
    if auth_header.lower().startswith("bearer "):
        token = auth_header[7:].strip()
        if token:
            return token
    query_token = websocket.query_params.get("token", "").strip()
    if query_token:
        return query_token
    raise UnauthorizedError("Missing Authorization header or token query parameter")


# ------------------------------------------------------------------
# Device Features (Admin)
# ------------------------------------------------------------------


async def get_all_feature_handler(
    request: Request,
    _admin: Annotated[AuthenticatedUser, Depends(require_admin)],
    service: Annotated[IotDeviceServiceProtocol, Depends(get_iot_device_service)],
) -> JSONResponse:
    features = await service.get_all_feature()
    return build_response(
        request,
        status_code=status.HTTP_200_OK,
        code=ResponseCode.SUCCESS,
        message="List feature device",
        data=features,
    )


async def get_one_feature_handler(
    request: Request,
    feature_id: int,
    _admin: Annotated[AuthenticatedUser, Depends(require_admin)],
    service: Annotated[IotDeviceServiceProtocol, Depends(get_iot_device_service)],
) -> JSONResponse:
    feature = await service.get_one_feature(feature_id)
    return build_response(
        request,
        status_code=status.HTTP_200_OK,
        code=ResponseCode.SUCCESS,
        message="Detail feature device",
        data=feature,
    )


async def add_feature_handler(
    request: Request,
    payload: DeviceFeatureCreate,
    _admin: Annotated[AuthenticatedUser, Depends(require_admin)],
    service: Annotated[IotDeviceServiceProtocol, Depends(get_iot_device_service)],
) -> JSONResponse:
    feature = await service.add_feature(payload)
    return build_response(
        request,
        status_code=status.HTTP_201_CREATED,
        code=ResponseCode.SUCCESS,
        message="Feature created!",
        data=feature,
    )


async def update_feature_handler(
    request: Request,
    feature_id: int,
    payload: DeviceFeatureUpdate,
    _admin: Annotated[AuthenticatedUser, Depends(require_admin)],
    service: Annotated[IotDeviceServiceProtocol, Depends(get_iot_device_service)],
) -> JSONResponse:
    feature = await service.update_feature(feature_id, payload)
    return build_response(
        request,
        status_code=status.HTTP_200_OK,
        code=ResponseCode.SUCCESS,
        message="Feature updated!",
        data=feature,
    )


async def delete_feature_handler(
    feature_id: int,
    _admin: Annotated[AuthenticatedUser, Depends(require_admin)],
    service: Annotated[IotDeviceServiceProtocol, Depends(get_iot_device_service)],
) -> Response:
    await service.delete_feature(feature_id)
    return Response(status_code=status.HTTP_204_NO_CONTENT)


# ------------------------------------------------------------------
# IoT Devices (Admin & User)
# ------------------------------------------------------------------


async def get_all_iot_device_handler(
    request: Request,
    _admin: Annotated[AuthenticatedUser, Depends(require_admin)],
    service: Annotated[IotDeviceServiceProtocol, Depends(get_iot_device_service)],
) -> JSONResponse:
    devices = await service.get_all_device()
    return build_response(
        request,
        status_code=status.HTTP_200_OK,
        code=ResponseCode.SUCCESS,
        message="List device user",
        data=devices,
    )


async def add_iot_device_handler(
    request: Request,
    payload: IotDeviceCreate,
    _admin: Annotated[AuthenticatedUser, Depends(require_admin)],
    service: Annotated[IotDeviceServiceProtocol, Depends(get_iot_device_service)],
) -> JSONResponse:
    device = await service.add_device(payload)
    return build_response(
        request,
        status_code=status.HTTP_201_CREATED,
        code=ResponseCode.SUCCESS,
        message="Device created!",
        data=device,
    )


async def delete_iot_device_handler(
    device_id: UUID,
    _admin: Annotated[AuthenticatedUser, Depends(require_admin)],
    service: Annotated[IotDeviceServiceProtocol, Depends(get_iot_device_service)],
) -> Response:
    await service.delete_device(device_id)
    return Response(status_code=status.HTTP_204_NO_CONTENT)


async def get_all_iot_device_user_handler(
    request: Request,
    current_user: Annotated[AuthenticatedUser, Depends(get_current_user)],
    service: Annotated[IotDeviceServiceProtocol, Depends(get_iot_device_service)],
) -> JSONResponse:
    devices = await service.get_user_all_device(current_user)
    return build_response(
        request,
        status_code=status.HTTP_200_OK,
        code=ResponseCode.SUCCESS,
        message="List your devices",
        data=devices,
    )


async def get_one_iot_device_handler(
    request: Request,
    device_id: UUID,
    current_user: Annotated[AuthenticatedUser, Depends(get_current_user)],
    service: Annotated[IotDeviceServiceProtocol, Depends(get_iot_device_service)],
) -> JSONResponse:
    device = await service.get_one_device(device_id, current_user)
    return build_response(
        request,
        status_code=status.HTTP_200_OK,
        code=ResponseCode.SUCCESS,
        message="Your device detail",
        data=device,
    )


async def update_iot_device_handler(
    request: Request,
    device_id: UUID,
    payload: IotDeviceUpdate,
    current_user: Annotated[AuthenticatedUser, Depends(get_current_user)],
    service: Annotated[IotDeviceServiceProtocol, Depends(get_iot_device_service)],
) -> JSONResponse:
    device = await service.update_device(device_id, payload, current_user)
    return build_response(
        request,
        status_code=status.HTTP_200_OK,
        code=ResponseCode.SUCCESS,
        message="Device updated!",
        data=device,
    )


async def delete_user_iot_device_handler(
    request: Request,
    device_id: UUID,
    current_user: Annotated[AuthenticatedUser, Depends(get_current_user)],
    service: Annotated[IotDeviceServiceProtocol, Depends(get_iot_device_service)],
) -> JSONResponse:
    device = await service.delete_user(device_id, current_user)
    return build_response(
        request,
        status_code=status.HTTP_200_OK,
        code=ResponseCode.SUCCESS,
        message="Your device deleted!",
        data=device,
    )


# ------------------------------------------------------------------
# Sensors
# ------------------------------------------------------------------


async def add_sensor_handler(
    request: Request,
    device_id: UUID,
    payload: DeviceSensorCreate,
    _admin: Annotated[AuthenticatedUser, Depends(require_admin)],
    service: Annotated[IotDeviceServiceProtocol, Depends(get_iot_device_service)],
) -> JSONResponse:
    sensor = await service.add_sensor(device_id, payload)
    return build_response(
        request,
        status_code=status.HTTP_200_OK,
        code=ResponseCode.SUCCESS,
        message="Success",
        data=sensor,
    )


async def delete_sensor_handler(
    sensor_id: UUID,
    _admin: Annotated[AuthenticatedUser, Depends(require_admin)],
    service: Annotated[IotDeviceServiceProtocol, Depends(get_iot_device_service)],
) -> Response:
    await service.delete_sensor(sensor_id)
    return Response(status_code=status.HTTP_204_NO_CONTENT)


async def get_all_sensor_admin_handler(
    request: Request,
    device_id: UUID,
    _admin: Annotated[AuthenticatedUser, Depends(require_admin)],
    service: Annotated[IotDeviceServiceProtocol, Depends(get_iot_device_service)],
) -> JSONResponse:
    sensors = await service.get_all_sensor(device_id)
    return build_response(
        request,
        status_code=status.HTTP_200_OK,
        code=ResponseCode.SUCCESS,
        message="Success",
        data=sensors,
    )


async def get_all_sensor_user_handler(
    request: Request,
    device_id: UUID,
    current_user: Annotated[AuthenticatedUser, Depends(get_current_user)],
    service: Annotated[IotDeviceServiceProtocol, Depends(get_iot_device_service)],
) -> JSONResponse:
    sensors = await service.get_all_sensor_user(device_id, current_user)
    return build_response(
        request,
        status_code=status.HTTP_200_OK,
        code=ResponseCode.SUCCESS,
        message="Success",
        data=sensors,
    )


async def update_sensor_handler(
    request: Request,
    device_id: UUID,
    sensor_id: UUID,
    payload: DeviceSensorUpdate,
    current_user: Annotated[AuthenticatedUser, Depends(get_current_user)],
    service: Annotated[IotDeviceServiceProtocol, Depends(get_iot_device_service)],
) -> JSONResponse:
    sensor = await service.update_sensor(device_id, sensor_id, current_user, payload)
    return build_response(
        request,
        status_code=status.HTTP_200_OK,
        code=ResponseCode.SUCCESS,
        message="Success",
        data=sensor,
    )


# ------------------------------------------------------------------
# Relays & Commands
# ------------------------------------------------------------------


async def add_relay_handler(
    request: Request,
    device_id: UUID,
    payload: DeviceRelayCreate,
    _admin: Annotated[AuthenticatedUser, Depends(require_admin)],
    service: Annotated[IotDeviceServiceProtocol, Depends(get_iot_device_service)],
) -> JSONResponse:
    relay = await service.add_relay(device_id, payload)
    return build_response(
        request,
        status_code=status.HTTP_201_CREATED,
        code=ResponseCode.SUCCESS,
        message="Resource created successfully",
        data=relay,
    )


async def delete_relay_handler(
    request: Request,
    relay_id: UUID,
    _admin: Annotated[AuthenticatedUser, Depends(require_admin)],
    service: Annotated[IotDeviceServiceProtocol, Depends(get_iot_device_service)],
) -> JSONResponse:
    relay = await service.delete_relay(relay_id)
    return build_response(
        request,
        status_code=status.HTTP_200_OK,
        code=ResponseCode.SUCCESS,
        message="Success",
        data=relay,
    )


async def get_all_relay_handler(
    request: Request,
    device_id: UUID,
    current_user: Annotated[AuthenticatedUser, Depends(get_current_user)],
    service: Annotated[IotDeviceServiceProtocol, Depends(get_iot_device_service)],
) -> JSONResponse:
    relays = await service.get_all_relay(device_id, current_user)
    return build_response(
        request,
        status_code=status.HTTP_200_OK,
        code=ResponseCode.SUCCESS,
        message="Success",
        data=relays,
    )


async def get_one_relay_handler(
    request: Request,
    device_id: UUID,
    relay_id: UUID,
    current_user: Annotated[AuthenticatedUser, Depends(get_current_user)],
    service: Annotated[IotDeviceServiceProtocol, Depends(get_iot_device_service)],
) -> JSONResponse:
    relay = await service.get_one_relay(device_id, relay_id, current_user)
    return build_response(
        request,
        status_code=status.HTTP_200_OK,
        code=ResponseCode.SUCCESS,
        message="Success",
        data=relay,
    )


async def update_relay_handler(
    request: Request,
    device_id: UUID,
    relay_id: UUID,
    payload: DeviceRelayUpdate,
    current_user: Annotated[AuthenticatedUser, Depends(get_current_user)],
    service: Annotated[IotDeviceServiceProtocol, Depends(get_iot_device_service)],
) -> JSONResponse:
    relay = await service.update_relay(device_id, relay_id, current_user, payload)
    return build_response(
        request,
        status_code=status.HTTP_200_OK,
        code=ResponseCode.SUCCESS,
        message="Success",
        data=relay,
    )


async def command_relay_handler(
    request: Request,
    device_id: UUID,
    payload: DeviceRelayCommand,
    current_user: Annotated[AuthenticatedUser, Depends(get_current_user)],
    service: Annotated[IotDeviceServiceProtocol, Depends(get_iot_device_service)],
) -> JSONResponse:
    result = await service.control_relay(device_id, current_user, payload)
    return build_response(
        request,
        status_code=status.HTTP_200_OK,
        code=ResponseCode.SUCCESS,
        message="Success",
        data=result,
    )


# ------------------------------------------------------------------
# Relay Schedulers (DB-Synced for Celery Beat + Worker)
# ------------------------------------------------------------------


async def get_all_scheduler_handler(
    request: Request,
    device_id: UUID,
    current_user: Annotated[AuthenticatedUser, Depends(get_current_user)],
    service: Annotated[IotDeviceServiceProtocol, Depends(get_iot_device_service)],
) -> JSONResponse:
    schedulers = await service.get_all_scheduler(device_id, current_user)
    return build_response(
        request,
        status_code=status.HTTP_200_OK,
        code=ResponseCode.SUCCESS,
        message="Success",
        data=schedulers,
    )


async def get_one_scheduler_handler(
    request: Request,
    device_id: UUID,
    scheduler_id: UUID,
    current_user: Annotated[AuthenticatedUser, Depends(get_current_user)],
    service: Annotated[IotDeviceServiceProtocol, Depends(get_iot_device_service)],
) -> JSONResponse:
    scheduler = await service.get_one_scheduler(device_id, scheduler_id, current_user)
    return build_response(
        request,
        status_code=status.HTTP_200_OK,
        code=ResponseCode.SUCCESS,
        message="Success",
        data=scheduler,
    )


async def add_scheduler_handler(
    request: Request,
    device_id: UUID,
    payload: DeviceRelaySchedulerCreate,
    current_user: Annotated[AuthenticatedUser, Depends(get_current_user)],
    service: Annotated[IotDeviceServiceProtocol, Depends(get_iot_device_service)],
) -> JSONResponse:
    scheduler = await service.add_scheduler(device_id, payload, current_user)
    return build_response(
        request,
        status_code=status.HTTP_200_OK,
        code=ResponseCode.SUCCESS,
        message="Success",
        data=scheduler,
    )


async def update_scheduler_handler(
    request: Request,
    device_id: UUID,
    scheduler_id: UUID,
    payload: DeviceRelaySchedulerUpdate,
    current_user: Annotated[AuthenticatedUser, Depends(get_current_user)],
    service: Annotated[IotDeviceServiceProtocol, Depends(get_iot_device_service)],
) -> JSONResponse:
    scheduler = await service.update_scheduler(device_id, scheduler_id, payload, current_user)
    return build_response(
        request,
        status_code=status.HTTP_200_OK,
        code=ResponseCode.SUCCESS,
        message="Success",
        data=scheduler,
    )


async def delete_scheduler_handler(
    device_id: UUID,
    scheduler_id: UUID,
    current_user: Annotated[AuthenticatedUser, Depends(get_current_user)],
    service: Annotated[IotDeviceServiceProtocol, Depends(get_iot_device_service)],
) -> Response:
    await service.delete_scheduler(device_id, scheduler_id, current_user)
    return Response(status_code=status.HTTP_204_NO_CONTENT)


# ------------------------------------------------------------------
# Streaming (SSE & WebSocket)
# ------------------------------------------------------------------


async def stream_sensor_handler(
    device_id: UUID,
    sensor_id: UUID,
    current_user: Annotated[AuthenticatedUser, Depends(get_current_user_stream)],
    service: Annotated[IotDeviceServiceProtocol, Depends(get_iot_device_service)],
    broadcaster: Annotated[MqttBroadcasterProtocol, Depends(get_mqtt_broadcaster)],
) -> StreamingResponse:
    target_topic = await service.stream_sensor(device_id, sensor_id, current_user)
    return StreamingResponse(
        sse_mqtt_event_stream(broadcaster, target_topic),
        media_type="text/event-stream",
        headers={
            "Cache-Control": "no-cache",
            "Connection": "keep-alive",
            "X-Accel-Buffering": "no",
        },
    )


async def ws_device_handler(
    websocket: WebSocket,
    device_id: UUID,
    auth_service: Annotated[AuthServiceProtocol, Depends(get_auth_service)],
    service: Annotated[IotDeviceServiceProtocol, Depends(get_iot_device_service)],
    broadcaster: Annotated[MqttBroadcasterProtocol, Depends(get_mqtt_broadcaster)],
    publisher: Annotated[MqttPublisherProtocol, Depends(get_mqtt_publisher)],
) -> None:
    try:
        raw_token = _extract_ws_token(websocket)
        current_user = auth_service.verify_access_token(raw_token)
        listen_topic, publish_topic = await service.stream_device_ws(device_id, current_user)
    except AppError as exc:
        await websocket.close(code=status.WS_1008_POLICY_VIOLATION, reason=exc.message)
        return

    await handle_ws_mqtt_forwarder(
        websocket=websocket,
        broadcaster=broadcaster,
        publisher=publisher,
        listen_topic=listen_topic,
        publish_topic=publish_topic,
    )
