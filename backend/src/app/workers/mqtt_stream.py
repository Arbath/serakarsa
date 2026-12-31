import asyncio
import json
import logging
from collections.abc import AsyncIterator
from typing import Any

from fastapi import WebSocket, WebSocketDisconnect

from app.domain.iot_device import MqttBroadcasterProtocol, MqttPublisherProtocol

logger = logging.getLogger(__name__)


async def sse_mqtt_event_stream(
    broadcaster: MqttBroadcasterProtocol,
    target_topic: str,
    *,
    keepalive_seconds: float = 15.0,
) -> AsyncIterator[str]:
    """Yield Server-Sent Events for MQTT messages matching `target_topic`."""
    queue = broadcaster.subscribe()
    try:
        while True:
            try:
                msg = await asyncio.wait_for(queue.get(), timeout=keepalive_seconds)
            except TimeoutError:
                yield ": keep-alive-ping\n\n"
                continue

            if msg.topic != target_topic:
                continue

            try:
                parsed_data: Any = json.loads(msg.payload)
            except json.JSONDecodeError:
                parsed_data = {"raw": msg.payload}

            envelope = {"topic": msg.topic, "data": parsed_data}
            yield f"data: {json.dumps(envelope)}\n\n"
    except asyncio.CancelledError:
        logger.debug("SSE client disconnected from topic: %s", target_topic)
        raise
    finally:
        broadcaster.unsubscribe(queue)


async def handle_ws_mqtt_forwarder(
    websocket: WebSocket,
    broadcaster: MqttBroadcasterProtocol,
    publisher: MqttPublisherProtocol,
    listen_topic: str,
    publish_topic: str,
) -> None:
    """Bridge a bidirectional WebSocket connection with MQTT listen/publish topics."""
    await websocket.accept()
    queue = broadcaster.subscribe()
    logger.info("WS client connected. Listen: %s | Publish: %s", listen_topic, publish_topic)

    async def forward_mqtt_to_ws() -> None:
        while True:
            msg = await queue.get()
            if msg.topic == listen_topic:
                await websocket.send_text(msg.payload)

    async def forward_ws_to_mqtt() -> None:
        while True:
            text = await websocket.receive_text()
            try:
                await publisher.publish(publish_topic, text)
                logger.debug("Forwarded WS command to MQTT %s: %s", publish_topic, text)
            except Exception:
                logger.exception("Failed publishing WS message to MQTT topic %s", publish_topic)

    mqtt_task = asyncio.create_task(forward_mqtt_to_ws(), name="ws-mqtt-to-client")
    ws_task = asyncio.create_task(forward_ws_to_mqtt(), name="ws-client-to-mqtt")
    try:
        done, pending = await asyncio.wait(
            {mqtt_task, ws_task},
            return_when=asyncio.FIRST_COMPLETED,
        )
        for task in pending:
            task.cancel()
        await asyncio.gather(*pending, return_exceptions=True)
        for task in done:
            exc = task.exception()
            if exc is not None and not isinstance(exc, WebSocketDisconnect):
                logger.debug("WebSocket forwarder ended with error: %s", exc)
    finally:
        broadcaster.unsubscribe(queue)
        logger.info("WebSocket MQTT forwarder closed for listen topic %s", listen_topic)
