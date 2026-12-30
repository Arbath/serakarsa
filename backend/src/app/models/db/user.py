from datetime import datetime
from uuid import UUID

from sqlalchemy import DateTime, Enum, String, Text, func
from sqlalchemy.dialects.postgresql import UUID as PGUUID
from sqlalchemy.orm import Mapped, mapped_column, relationship

from app.database import Base
from app.models.enums import GenderUsers, RoleUsers, StatusUsers
from app.utils.uuid import generate_uuid7


class UserModel(Base):
    """Database model for the `users` table."""

    __tablename__ = "users"

    id: Mapped[UUID] = mapped_column(
        PGUUID(as_uuid=True),
        primary_key=True,
        default=generate_uuid7,
    )
    first_name: Mapped[str] = mapped_column(String(100), nullable=False)
    last_name: Mapped[str] = mapped_column(String(100), nullable=False)
    email: Mapped[str] = mapped_column(String(255), unique=True, index=True, nullable=False)
    password_hash: Mapped[str] = mapped_column(String(255), nullable=False)
    gender: Mapped[GenderUsers | None] = mapped_column(
        Enum(
            GenderUsers,
            name="gender_users",
            values_callable=lambda obj: [item.value for item in obj],
        ),
        nullable=True,
    )
    birthday: Mapped[datetime | None] = mapped_column(DateTime(timezone=True), nullable=True)
    phone_number: Mapped[str] = mapped_column(
        String(30),
        default="",
        server_default="",
        nullable=False,
    )
    address: Mapped[str] = mapped_column(
        Text,
        default="",
        server_default="",
        nullable=False,
    )
    role: Mapped[RoleUsers] = mapped_column(
        Enum(
            RoleUsers,
            name="role_users",
            values_callable=lambda obj: [item.value for item in obj],
        ),
        default=RoleUsers.USER,
        server_default=RoleUsers.USER.value,
        nullable=False,
    )
    status: Mapped[StatusUsers] = mapped_column(
        Enum(
            StatusUsers,
            name="status_users",
            values_callable=lambda obj: [item.value for item in obj],
        ),
        default=StatusUsers.INACTIVE,
        server_default=StatusUsers.INACTIVE.value,
        nullable=False,
    )
    created_at: Mapped[datetime] = mapped_column(
        DateTime(timezone=True),
        server_default=func.now(),
        nullable=False,
    )
    updated_at: Mapped[datetime] = mapped_column(
        DateTime(timezone=True),
        server_default=func.now(),
        onupdate=func.now(),
        nullable=False,
    )

    tokens = relationship("TokenModel", back_populates="user", cascade="all, delete-orphan")
    notifications = relationship(
        "NotificationModel", back_populates="user", cascade="all, delete-orphan"
    )
    devices = relationship("DeviceModel", back_populates="user", cascade="all, delete-orphan")
