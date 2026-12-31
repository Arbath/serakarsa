from fastapi import APIRouter

from app.routes import agent, auth, device, docs, health, iot_device, notification, user

api_router = APIRouter()
api_router.include_router(docs.router)
api_router.include_router(health.router)
api_router.include_router(auth.router)
# Register notification and device routers before user.router so static paths like
# `/api/user/notifications` and `/api/user/devices` take precedence over `/api/user/{user_id}`.
api_router.include_router(notification.router)
api_router.include_router(device.router)
api_router.include_router(user.router)
api_router.include_router(iot_device.router)
api_router.include_router(iot_device.stream_router)
api_router.include_router(agent.router)
