from typing import Any

from fastapi import APIRouter, status

from app.handlers.iot_device import (
    add_feature_handler,
    add_iot_device_handler,
    add_relay_handler,
    add_scheduler_handler,
    add_sensor_handler,
    command_relay_handler,
    delete_feature_handler,
    delete_iot_device_handler,
    delete_relay_handler,
    delete_scheduler_handler,
    delete_sensor_handler,
    delete_user_iot_device_handler,
    get_all_feature_handler,
    get_all_iot_device_handler,
    get_all_iot_device_user_handler,
    get_all_relay_handler,
    get_all_scheduler_handler,
    get_all_sensor_admin_handler,
    get_all_sensor_user_handler,
    get_one_feature_handler,
    get_one_iot_device_handler,
    get_one_relay_handler,
    get_one_scheduler_handler,
    stream_sensor_handler,
    update_feature_handler,
    update_iot_device_handler,
    update_relay_handler,
    update_scheduler_handler,
    update_sensor_handler,
    ws_device_handler,
)
from app.models.common import WebResponse
from app.models.iot_device import (
    DeviceFeature,
    DeviceRelay,
    DeviceRelayCommand,
    DeviceRelayScheduler,
    DeviceSensor,
    IotDeviceResponse,
)

router = APIRouter(prefix="/api/iot")
stream_router = APIRouter(prefix="/api/iot/stream")

_ERROR_MODEL = WebResponse[None]


def _err(description: str) -> dict[str, Any]:
    return {"model": _ERROR_MODEL, "description": description}


# ------------------------------------------------------------------
# Device Features (Admin)
# ------------------------------------------------------------------

router.add_api_route(
    "/admin/device/feature",
    get_all_feature_handler,
    methods=["GET"],
    tags=["IoT Device Features"],
    response_model=WebResponse[list[DeviceFeature]],
    summary="List all IoT device features (admin only)",
    responses={
        200: {"model": WebResponse[list[DeviceFeature]], "description": "List of device features"},
        401: _err("Missing, invalid, or expired Bearer token"),
        403: _err("Admin role required"),
    },
)
router.add_api_route(
    "/admin/device/feature",
    add_feature_handler,
    methods=["POST"],
    tags=["IoT Device Features"],
    status_code=status.HTTP_201_CREATED,
    response_model=WebResponse[DeviceFeature],
    summary="Create an IoT device feature (admin only)",
    responses={
        201: {"model": WebResponse[DeviceFeature], "description": "Feature created"},
        400: _err("Feature name already exists"),
        401: _err("Missing, invalid, or expired Bearer token"),
        403: _err("Admin role required"),
        422: _err("Request body failed schema validation"),
    },
)
router.add_api_route(
    "/admin/device/feature/{feature_id}",
    get_one_feature_handler,
    methods=["GET"],
    tags=["IoT Device Features"],
    response_model=WebResponse[DeviceFeature],
    summary="Get an IoT device feature by ID (admin only)",
    responses={
        200: {"model": WebResponse[DeviceFeature], "description": "Feature detail"},
        401: _err("Missing, invalid, or expired Bearer token"),
        403: _err("Admin role required"),
        404: _err("Feature not found"),
    },
)
router.add_api_route(
    "/admin/device/feature/{feature_id}",
    update_feature_handler,
    methods=["PATCH"],
    tags=["IoT Device Features"],
    response_model=WebResponse[DeviceFeature],
    summary="Update an IoT device feature (admin only)",
    responses={
        200: {"model": WebResponse[DeviceFeature], "description": "Updated feature"},
        400: _err("Feature name already exists"),
        401: _err("Missing, invalid, or expired Bearer token"),
        403: _err("Admin role required"),
        404: _err("Feature not found"),
        422: _err("Request body failed schema validation"),
    },
)
router.add_api_route(
    "/admin/device/feature/{feature_id}",
    delete_feature_handler,
    methods=["DELETE"],
    tags=["IoT Device Features"],
    status_code=status.HTTP_204_NO_CONTENT,
    summary="Delete an IoT device feature (admin only)",
    responses={
        204: {"description": "Feature deleted"},
        401: _err("Missing, invalid, or expired Bearer token"),
        403: _err("Admin role required"),
        404: _err("Feature not found"),
    },
)

# ------------------------------------------------------------------
# IoT Devices (Admin & User)
# ------------------------------------------------------------------

router.add_api_route(
    "/admin/device",
    get_all_iot_device_handler,
    methods=["GET"],
    tags=["IoT Devices"],
    response_model=WebResponse[list[IotDeviceResponse]],
    summary="List all IoT devices (admin only)",
    responses={
        200: {"model": WebResponse[list[IotDeviceResponse]], "description": "All IoT devices"},
        401: _err("Missing, invalid, or expired Bearer token"),
        403: _err("Admin role required"),
    },
)
router.add_api_route(
    "/admin/device",
    add_iot_device_handler,
    methods=["POST"],
    tags=["IoT Devices"],
    status_code=status.HTTP_201_CREATED,
    response_model=WebResponse[IotDeviceResponse],
    summary="Register a new IoT device (admin only)",
    responses={
        201: {"model": WebResponse[IotDeviceResponse], "description": "IoT device created"},
        400: _err("Serial already exists or invalid user/feature ID"),
        401: _err("Missing, invalid, or expired Bearer token"),
        403: _err("Admin role required"),
        422: _err("Request body failed schema validation"),
    },
)
router.add_api_route(
    "/admin/device/{device_id}",
    delete_iot_device_handler,
    methods=["DELETE"],
    tags=["IoT Devices"],
    status_code=status.HTTP_204_NO_CONTENT,
    summary="Permanently delete an IoT device (admin only)",
    responses={
        204: {"description": "IoT device deleted"},
        400: _err("Invalid `device_id` UUID path parameter"),
        401: _err("Missing, invalid, or expired Bearer token"),
        403: _err("Admin role required"),
        404: _err("Device not found"),
    },
)
router.add_api_route(
    "/device",
    get_all_iot_device_user_handler,
    methods=["GET"],
    tags=["IoT Devices"],
    response_model=WebResponse[list[IotDeviceResponse]],
    summary="List IoT devices owned by the current user",
    responses={
        200: {"model": WebResponse[list[IotDeviceResponse]], "description": "User IoT devices"},
        401: _err("Missing, invalid, or expired Bearer token"),
    },
)
router.add_api_route(
    "/device/{device_id}",
    get_one_iot_device_handler,
    methods=["GET"],
    tags=["IoT Devices"],
    response_model=WebResponse[IotDeviceResponse],
    summary="Get detail of an IoT device",
    responses={
        200: {"model": WebResponse[IotDeviceResponse], "description": "IoT device detail"},
        400: _err("Invalid `device_id` UUID path parameter"),
        401: _err("Missing, invalid, or expired Bearer token"),
        404: _err("Device not found"),
    },
)
router.add_api_route(
    "/device/{device_id}",
    update_iot_device_handler,
    methods=["PATCH"],
    tags=["IoT Devices"],
    response_model=WebResponse[IotDeviceResponse],
    summary="Update an IoT device",
    description=(
        "Standard users may only rename devices they own. Admin and moderator roles may "
        "update serial, model, user binding, and attached feature IDs."
    ),
    responses={
        200: {"model": WebResponse[IotDeviceResponse], "description": "Updated IoT device"},
        400: _err("Invalid UUID, duplicate serial, or invalid feature/user ID"),
        401: _err("Missing, invalid, or expired Bearer token"),
        404: _err("Device not found"),
        422: _err("Request body failed schema validation"),
    },
)
router.add_api_route(
    "/device/{device_id}",
    delete_user_iot_device_handler,
    methods=["DELETE"],
    tags=["IoT Devices"],
    response_model=WebResponse[IotDeviceResponse],
    summary="Unbind the current user from an IoT device",
    description="Clears `user_id` on the device owned by the authenticated user.",
    responses={
        200: {"model": WebResponse[IotDeviceResponse], "description": "Unbound IoT device"},
        400: _err("Invalid `device_id` UUID path parameter"),
        401: _err("Missing, invalid, or expired Bearer token"),
        404: _err("Device not found"),
    },
)

# ------------------------------------------------------------------
# Sensors
# ------------------------------------------------------------------

router.add_api_route(
    "/admin/device/{device_id}/sensor",
    add_sensor_handler,
    methods=["POST"],
    tags=["IoT Sensors"],
    response_model=WebResponse[DeviceSensor],
    summary="Add a sensor to an IoT device (admin only)",
    responses={
        200: {"model": WebResponse[DeviceSensor], "description": "Sensor created"},
        400: _err("Invalid `device_id` UUID path parameter"),
        401: _err("Missing, invalid, or expired Bearer token"),
        403: _err("Admin role required"),
        404: _err("Device not found"),
        422: _err("Request body failed schema validation"),
    },
)
router.add_api_route(
    "/admin/device/sensor/{sensor_id}",
    delete_sensor_handler,
    methods=["DELETE"],
    tags=["IoT Sensors"],
    status_code=status.HTTP_204_NO_CONTENT,
    summary="Delete a sensor (admin only)",
    responses={
        204: {"description": "Sensor deleted"},
        400: _err("Invalid `sensor_id` UUID path parameter"),
        401: _err("Missing, invalid, or expired Bearer token"),
        403: _err("Admin role required"),
        404: _err("Sensor not found"),
    },
)
router.add_api_route(
    "/admin/device/{device_id}/sensor",
    get_all_sensor_admin_handler,
    methods=["GET"],
    tags=["IoT Sensors"],
    response_model=WebResponse[list[DeviceSensor]],
    summary="List all sensors of an IoT device (admin only)",
    responses={
        200: {"model": WebResponse[list[DeviceSensor]], "description": "Device sensors"},
        400: _err("Invalid `device_id` UUID path parameter"),
        401: _err("Missing, invalid, or expired Bearer token"),
        403: _err("Admin role required"),
    },
)
router.add_api_route(
    "/device/{device_id}/sensor",
    get_all_sensor_user_handler,
    methods=["GET"],
    tags=["IoT Sensors"],
    response_model=WebResponse[list[DeviceSensor]],
    summary="List sensors attached to a device",
    responses={
        200: {"model": WebResponse[list[DeviceSensor]], "description": "Device sensors"},
        400: _err("Invalid `device_id` UUID path parameter"),
        401: _err("Missing, invalid, or expired Bearer token"),
        404: _err("Device not found"),
    },
)
router.add_api_route(
    "/device/{device_id}/sensor/{sensor_id}",
    update_sensor_handler,
    methods=["PATCH"],
    tags=["IoT Sensors"],
    response_model=WebResponse[DeviceSensor],
    summary="Update a sensor on an IoT device",
    description=(
        "Standard users may only rename sensors on devices they own. Admin and moderator "
        "roles may update model and telemetry data as well."
    ),
    responses={
        200: {"model": WebResponse[DeviceSensor], "description": "Updated sensor"},
        400: _err("Invalid UUID path parameter"),
        401: _err("Missing, invalid, or expired Bearer token"),
        404: _err("Device or sensor not found"),
        422: _err("Request body failed schema validation"),
    },
)

# ------------------------------------------------------------------
# Relays & Relay Commands (register static paths before `{relay_id}`)
# ------------------------------------------------------------------

router.add_api_route(
    "/admin/device/{device_id}/relay",
    add_relay_handler,
    methods=["POST"],
    tags=["IoT Relays"],
    status_code=status.HTTP_201_CREATED,
    response_model=WebResponse[DeviceRelay],
    summary="Add a relay to an IoT device (admin only)",
    responses={
        201: {"model": WebResponse[DeviceRelay], "description": "Relay created"},
        400: _err("Invalid `device_id` UUID path parameter"),
        401: _err("Missing, invalid, or expired Bearer token"),
        403: _err("Admin role required"),
        404: _err("Device not found"),
        422: _err("Request body failed schema validation"),
    },
)
router.add_api_route(
    "/admin/device/relay/{relay_id}",
    delete_relay_handler,
    methods=["DELETE"],
    tags=["IoT Relays"],
    response_model=WebResponse[DeviceRelay],
    summary="Delete a relay (admin only)",
    responses={
        200: {"model": WebResponse[DeviceRelay], "description": "Deleted relay"},
        400: _err("Invalid `relay_id` UUID path parameter"),
        401: _err("Missing, invalid, or expired Bearer token"),
        403: _err("Admin role required"),
        404: _err("Relay not found"),
    },
)
router.add_api_route(
    "/device/{device_id}/relay",
    get_all_relay_handler,
    methods=["GET"],
    tags=["IoT Relays"],
    response_model=WebResponse[list[DeviceRelay]],
    summary="List relays attached to a device",
    responses={
        200: {"model": WebResponse[list[DeviceRelay]], "description": "Device relays"},
        400: _err("Invalid `device_id` UUID path parameter"),
        401: _err("Missing, invalid, or expired Bearer token"),
        404: _err("Device not found"),
    },
)
router.add_api_route(
    "/device/{device_id}/relay/command",
    command_relay_handler,
    methods=["POST"],
    tags=["IoT Relays"],
    response_model=WebResponse[DeviceRelayCommand],
    summary="Send a live MQTT command to one or more relays",
    description=(
        "Publishes the formatted command payload (`R1=ON\\nR1_D=10\\n`) to "
        "`device/{device_id}/relay/command` over Mosquitto WSS."
    ),
    responses={
        200: {"model": WebResponse[DeviceRelayCommand], "description": "Command published"},
        400: _err("Invalid UUID or MQTT broker publish failed"),
        401: _err("Missing, invalid, or expired Bearer token"),
        404: _err("Device not found"),
        422: _err("Request body failed schema validation"),
    },
)

# ------------------------------------------------------------------
# Relay Schedulers (register before `/relay/{relay_id}`!)
# ------------------------------------------------------------------

router.add_api_route(
    "/device/{device_id}/relay/schedule",
    get_all_scheduler_handler,
    methods=["GET"],
    tags=["IoT Relay Schedules"],
    response_model=WebResponse[list[DeviceRelayScheduler]],
    summary="List relay schedules for a device",
    responses={
        200: {"model": WebResponse[list[DeviceRelayScheduler]], "description": "Relay schedules"},
        400: _err("Invalid `device_id` UUID path parameter"),
        401: _err("Missing, invalid, or expired Bearer token"),
        404: _err("Device not found"),
    },
)
router.add_api_route(
    "/device/{device_id}/relay/schedule",
    add_scheduler_handler,
    methods=["POST"],
    tags=["IoT Relay Schedules"],
    response_model=WebResponse[DeviceRelayScheduler],
    summary="Create a DB-synced relay schedule (UTC)",
    description=(
        "Persists a relay schedule in PostgreSQL with `next_run_at` in UTC. Celery Beat "
        "dispatches due schedules through Redis without losing schedules across Redis restarts. "
        "When `repeat` is empty, the schedule runs once and automatically disables itself."
    ),
    responses={
        200: {"model": WebResponse[DeviceRelayScheduler], "description": "Schedule created"},
        400: _err("Invalid `device_id` UUID path parameter"),
        401: _err("Missing, invalid, or expired Bearer token"),
        404: _err("Device not found"),
        422: _err("Request body failed schema validation"),
    },
)
router.add_api_route(
    "/device/{device_id}/relay/schedule/{scheduler_id}",
    get_one_scheduler_handler,
    methods=["GET"],
    tags=["IoT Relay Schedules"],
    response_model=WebResponse[DeviceRelayScheduler],
    summary="Get a relay schedule by ID",
    responses={
        200: {"model": WebResponse[DeviceRelayScheduler], "description": "Relay schedule detail"},
        400: _err("Invalid UUID path parameter"),
        401: _err("Missing, invalid, or expired Bearer token"),
        404: _err("Device or schedule not found"),
    },
)
router.add_api_route(
    "/device/{device_id}/relay/schedule/{scheduler_id}",
    update_scheduler_handler,
    methods=["PATCH"],
    tags=["IoT Relay Schedules"],
    response_model=WebResponse[DeviceRelayScheduler],
    summary="Update a relay schedule",
    responses={
        200: {"model": WebResponse[DeviceRelayScheduler], "description": "Updated relay schedule"},
        400: _err("Invalid UUID path parameter"),
        401: _err("Missing, invalid, or expired Bearer token"),
        404: _err("Device or schedule not found"),
        422: _err("Request body failed schema validation"),
    },
)
router.add_api_route(
    "/device/{device_id}/relay/schedule/{scheduler_id}",
    delete_scheduler_handler,
    methods=["DELETE"],
    tags=["IoT Relay Schedules"],
    status_code=status.HTTP_204_NO_CONTENT,
    summary="Delete a relay schedule",
    responses={
        204: {"description": "Relay schedule deleted"},
        400: _err("Invalid UUID path parameter"),
        401: _err("Missing, invalid, or expired Bearer token"),
        404: _err("Device or schedule not found"),
    },
)

router.add_api_route(
    "/device/{device_id}/relay/{relay_id}",
    get_one_relay_handler,
    methods=["GET"],
    tags=["IoT Relays"],
    response_model=WebResponse[DeviceRelay],
    summary="Get a relay by ID",
    responses={
        200: {"model": WebResponse[DeviceRelay], "description": "Relay detail"},
        400: _err("Invalid UUID path parameter"),
        401: _err("Missing, invalid, or expired Bearer token"),
        404: _err("Device or relay not found"),
    },
)
router.add_api_route(
    "/device/{device_id}/relay/{relay_id}",
    update_relay_handler,
    methods=["PATCH"],
    tags=["IoT Relays"],
    response_model=WebResponse[DeviceRelay],
    summary="Update a relay on an IoT device",
    description=(
        "Standard users may only update `name` and `description` on devices they own. "
        "Admin and moderator roles may update all relay fields."
    ),
    responses={
        200: {"model": WebResponse[DeviceRelay], "description": "Updated relay"},
        400: _err("Invalid UUID path parameter"),
        401: _err("Missing, invalid, or expired Bearer token"),
        404: _err("Device or relay not found"),
        422: _err("Request body failed schema validation"),
    },
)

# ------------------------------------------------------------------
# Streaming (SSE & WebSocket)
# ------------------------------------------------------------------

stream_router.add_api_route(
    "/device/{device_id}/sensor/{sensor_id}",
    stream_sensor_handler,
    methods=["GET"],
    tags=["IoT Streaming"],
    summary="Stream real-time sensor telemetry via Server-Sent Events (SSE)",
    description=(
        "Opens a `text/event-stream` forwarding MQTT messages from "
        "`device/{device_id}/sensor/{sensor_id}/telemetry` with 15s keep-alive pings. "
        "Authenticates via `Authorization: Bearer <jwt>` header or `?token=<jwt>` query parameter."
    ),
    responses={
        200: {
            "description": "SSE telemetry stream",
            "content": {"text/event-stream": {"schema": {"type": "string"}}},
        },
        400: _err("Invalid UUID path parameter"),
        401: _err("Missing, invalid, or expired Bearer token"),
        404: _err("Device or sensor not found"),
    },
)
stream_router.add_api_websocket_route(
    "/device/{device_id}",
    ws_device_handler,
)
