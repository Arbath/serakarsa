import asyncio
import contextlib
import json
import logging
import ssl
from typing import Any
from uuid import UUID, uuid4

import aiomqtt
from sqlalchemy.ext.asyncio import AsyncSession, async_sessionmaker

from app.config import Settings
from app.domain.iot_device import (
    MqttBroadcasterProtocol,
    MqttMessageEvent,
)
from app.services.repositories.iot_device_repository import (
    SQLAlchemyDeviceRelayRepository,
    SQLAlchemyDeviceSensorRepository,
)

logger = logging.getLogger(__name__)


class MqttBroadcaster:
    """In-process fan-out broadcaster for forwarding MQTT messages to SSE/WS clients."""

    def __init__(self, *, max_queue_size: int = 100) -> None:
        self._max_queue_size = max_queue_size
        self._subscribers: set[asyncio.Queue[MqttMessageEvent]] = set()

    def subscribe(self) -> asyncio.Queue[MqttMessageEvent]:
        queue: asyncio.Queue[MqttMessageEvent] = asyncio.Queue(maxsize=self._max_queue_size)
        self._subscribers.add(queue)
        return queue

    def unsubscribe(self, queue: asyncio.Queue[MqttMessageEvent]) -> None:
        self._subscribers.discard(queue)

    def broadcast(self, message: MqttMessageEvent) -> None:
        for queue in list(self._subscribers):
            if queue.full():
                with contextlib.suppress(asyncio.QueueEmpty):
                    queue.get_nowait()
            with contextlib.suppress(asyncio.QueueFull):
                queue.put_nowait(message)


def parse_relay_telemetry(payload: str) -> dict[str, str]:
    """Parse plain-text ESP32 relay telemetry lines into `{relay_code: 'ON'|'OFF'}`."""
    relay_statuses: dict[str, str] = {}
    for raw_line in payload.splitlines():
        line = raw_line.strip()
        if not line or line.startswith("OK") or "=" not in line:
            continue
        key_raw, val_raw = line.split("=", 1)
        key = key_raw.strip().upper()
        value = val_raw.strip().upper()
        if 1 <= len(key) <= 3 and "_" not in key and value in {"ON", "OFF"}:
            relay_statuses[key] = value
    return relay_statuses


async def process_mqtt_message(
    topic: str,
    payload: str,
    *,
    session_factory: async_sessionmaker[AsyncSession] | None,
    broadcaster: MqttBroadcasterProtocol,
) -> None:
    """Broadcast incoming MQTT message and persist known sensor/relay telemetry topics."""
    logger.debug("MQTT Topic: %s | Payload: %s", topic, payload)
    broadcaster.broadcast(MqttMessageEvent(topic=topic, payload=payload))

    if session_factory is None:
        return

    parts = topic.split("/")
    try:
        if (
            len(parts) == 5
            and parts[0] == "device"
            and parts[2] == "sensor"
            and parts[4] == "telemetry"
        ):
            await _handle_sensor_telemetry(session_factory, parts[1], parts[3], payload)
        elif (
            len(parts) == 4
            and parts[0] == "device"
            and parts[2] == "relay"
            and parts[3] == "telemetry"
        ):
            await _handle_relay_telemetry(session_factory, parts[1], payload)
    except Exception:
        logger.exception("Error processing MQTT topic '%s'", topic)


async def _handle_sensor_telemetry(
    session_factory: async_sessionmaker[AsyncSession],
    device_id_str: str,
    sensor_id_str: str,
    payload: str,
) -> None:
    UUID(device_id_str)
    sensor_uuid = UUID(sensor_id_str)
    json_data: Any = json.loads(payload)

    async with session_factory() as session:
        sensor_repo = SQLAlchemyDeviceSensorRepository(session)
        await sensor_repo.update_telemetry(sensor_uuid, json_data)
    logger.debug("MQTT Device: %s | Sensor %s telemetry updated", device_id_str, sensor_id_str)


async def _handle_relay_telemetry(
    session_factory: async_sessionmaker[AsyncSession],
    device_id_str: str,
    payload: str,
) -> None:
    device_uuid = UUID(device_id_str)
    relay_statuses = parse_relay_telemetry(payload)
    if not relay_statuses:
        logger.warning("Device: %s | No valid relay status found in payload", device_id_str)
        return

    async with session_factory() as session:
        relay_repo = SQLAlchemyDeviceRelayRepository(session)
        updated_count = await relay_repo.update_statuses(device_uuid, relay_statuses)
    logger.debug(
        "Device: %s | Parsed %d relays | Updated %d rows in DB",
        device_id_str,
        len(relay_statuses),
        updated_count,
    )


def build_mqtt_client(
    settings: Settings,
    *,
    client_id_prefix: str = "serakarsa-backend",
) -> aiomqtt.Client:
    """Create a configured aiomqtt.Client supporting Mosquitto WSS (default) or TCP."""
    use_tls = settings.mqtt_use_tls or settings.mqtt_port in (443, 8883)
    tls_context = ssl.create_default_context() if use_tls else None
    ws_path = (
        settings.mqtt_ws_path
        if settings.mqtt_transport == "websockets" and settings.mqtt_ws_path
        else None
    )
    return aiomqtt.Client(
        hostname=settings.mqtt_host,
        port=settings.mqtt_port,
        username=settings.mqtt_user or None,
        password=settings.mqtt_password or None,
        identifier=f"{client_id_prefix}-{uuid4()}",
        transport=settings.mqtt_transport,
        keepalive=settings.mqtt_keepalive,
        tls_context=tls_context,
        websocket_path=ws_path,
    )


async def publish_mqtt_once(settings: Settings, topic: str, payload: str) -> None:
    """Open a short-lived MQTT (WSS/TCP) connection and publish a single QoS 1 message."""
    if not settings.mqtt_host.strip():
        raise RuntimeError("MQTT_HOST is not configured")
    async with build_mqtt_client(settings, client_id_prefix="serakarsa-pub") as client:
        await client.publish(topic, payload=payload, qos=1, retain=False)


class MqttWorker:
    """Background MQTT subscriber + publisher managed by FastAPI lifespan."""

    def __init__(
        self,
        *,
        settings: Settings,
        session_factory: async_sessionmaker[AsyncSession] | None,
        broadcaster: MqttBroadcasterProtocol,
    ) -> None:
        self._settings = settings
        self._session_factory = session_factory
        self._broadcaster = broadcaster
        self._active_client: aiomqtt.Client | None = None
        self._loop_task: asyncio.Task[None] | None = None
        self._inflight_tasks: set[asyncio.Task[None]] = set()
        self._stop_event = asyncio.Event()

    @property
    def is_configured(self) -> bool:
        return bool(self._settings.mqtt_host.strip())

    def start(self) -> None:
        """Start the background MQTT subscribe/reconnect loop if MQTT_HOST is configured."""
        if not self.is_configured:
            logger.info("MQTT_HOST is empty; skipping MQTT background worker startup")
            return
        if self._loop_task is not None and not self._loop_task.done():
            return
        self._stop_event.clear()
        self._loop_task = asyncio.create_task(self._run_loop(), name="mqtt-wss-worker")

    async def stop(self) -> None:
        """Stop the background MQTT worker and wait for in-flight message tasks."""
        self._stop_event.set()
        if self._loop_task is not None:
            self._loop_task.cancel()
            with contextlib.suppress(asyncio.CancelledError):
                await self._loop_task
            self._loop_task = None
        self._active_client = None

        if self._inflight_tasks:
            for task in list(self._inflight_tasks):
                task.cancel()
            await asyncio.gather(*self._inflight_tasks, return_exceptions=True)
            self._inflight_tasks.clear()

    async def publish(self, topic: str, payload: str) -> None:
        """Publish a plain-text payload with QoS 1 to the MQTT broker."""
        client = self._active_client
        if client is not None:
            await client.publish(topic, payload=payload, qos=1, retain=False)
            return
        if self.is_configured:
            await publish_mqtt_once(self._settings, topic, payload)
            return
        raise RuntimeError("MQTT broker is not configured or not connected")

    async def publish_json(self, topic: str, payload: Any) -> None:
        """Serialize a payload to JSON and publish it with QoS 1."""
        await self.publish(topic, json.dumps(payload))

    def _spawn_message_task(self, topic: str, payload: str) -> None:
        task = asyncio.create_task(
            process_mqtt_message(
                topic,
                payload,
                session_factory=self._session_factory,
                broadcaster=self._broadcaster,
            )
        )
        self._inflight_tasks.add(task)
        task.add_done_callback(self._inflight_tasks.discard)

    async def _run_loop(self) -> None:
        while not self._stop_event.is_set():
            try:
                async with build_mqtt_client(self._settings) as client:
                    self._active_client = client
                    await client.subscribe("#", qos=1)
                    logger.info(
                        "Connected to MQTT broker %s:%s (transport=%s, tls=%s, path=%s)",
                        self._settings.mqtt_host,
                        self._settings.mqtt_port,
                        self._settings.mqtt_transport,
                        self._settings.mqtt_use_tls or self._settings.mqtt_port in (443, 8883),
                        self._settings.mqtt_ws_path,
                    )
                    async for message in client.messages:
                        if self._stop_event.is_set():
                            break
                        raw = message.payload
                        if isinstance(raw, bytes | bytearray):
                            msg_str = raw.decode("utf-8", errors="replace")
                        else:
                            msg_str = str(raw)
                        self._spawn_message_task(str(message.topic), msg_str)
            except asyncio.CancelledError:
                break
            except aiomqtt.MqttError as exc:
                logger.warning(
                    "MQTT worker disconnected (%s). Retrying in %.1fs...",
                    exc,
                    self._settings.mqtt_reconnect_delay_seconds,
                )
            except Exception:
                logger.exception(
                    "Unexpected MQTT worker error. Retrying in %.1fs...",
                    self._settings.mqtt_reconnect_delay_seconds,
                )
            finally:
                self._active_client = None

            if not self._stop_event.is_set():
                await asyncio.sleep(self._settings.mqtt_reconnect_delay_seconds)
