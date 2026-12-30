from datetime import datetime
from uuid import UUID

from pydantic import BaseModel, Field


class CreateDeviceUser(BaseModel):
    """Request payload for registering or updating a user's FCM device."""

    name: str = Field(min_length=1, max_length=150, examples=["Pixel 8"])
    fcm_token: str = Field(min_length=1, max_length=512, examples=["eXaMpLeFcMtOkEn..."])
    platform: str = Field(min_length=1, max_length=50, examples=["Android"])


class DeviceUser(BaseModel):
    """Registered FCM device belonging to a user."""

    id: UUID
    user_id: UUID
    name: str
    fcm_token: str
    platform: str
    updated_at: datetime
