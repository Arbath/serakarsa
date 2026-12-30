from datetime import UTC, datetime
from uuid import UUID

from app.domain.entities import UserRecord
from app.domain.exceptions import BadRequestError, NotFoundError
from app.domain.notification import NotificationServiceProtocol
from app.domain.repositories import TokenRepositoryProtocol, UserRepositoryProtocol
from app.models.enums import ResponseCode
from app.models.user import UpdateUserReq, User, UserReq, UserRes, UserUpdate
from app.utils.security import hash_password_async
from app.utils.uuid import generate_uuid7


def _to_user(record: UserRecord) -> User:
    return User(
        id=record.id,
        first_name=record.first_name,
        last_name=record.last_name,
        email=record.email,
        role=record.role,
        status=record.status,
    )


def _to_user_res(record: UserRecord) -> UserRes:
    return UserRes(
        id=record.id,
        first_name=record.first_name,
        last_name=record.last_name,
        gender=record.gender,
        birthday=record.birthday,
        email=record.email,
        phone_number=record.phone_number,
        role=record.role,
        status=record.status,
        address=record.address,
    )


class UserService:
    """Business logic for user profiles and administrative user management."""

    def __init__(
        self,
        *,
        user_repo: UserRepositoryProtocol,
        token_repo: TokenRepositoryProtocol,
        notification_service: NotificationServiceProtocol | None = None,
    ) -> None:
        self._user_repo = user_repo
        self._token_repo = token_repo
        self._notification_service = notification_service

    async def get_profile(self, user_id: UUID) -> UserRes:
        user = await self._user_repo.find_by_id(user_id)
        if user is None:
            raise NotFoundError("Data tidak ditemukan")
        return _to_user_res(user)

    async def update_profile(self, user_id: UUID, payload: UpdateUserReq) -> UserRes:
        user = await self._user_repo.find_by_id(user_id)
        if user is None:
            raise NotFoundError("Data tidak ditemukan")

        if payload.email is not None:
            normalized_email = str(payload.email).lower()
            if normalized_email != user.email.lower():
                existing = await self._user_repo.find_by_email(normalized_email)
                if existing is not None:
                    raise BadRequestError(
                        "Email already exists!",
                        code=ResponseCode.EMAIL_ALREADY_EXISTS,
                    )
                user.email = normalized_email

        if payload.first_name is not None:
            user.first_name = payload.first_name
        if payload.last_name is not None:
            user.last_name = payload.last_name
        if payload.gender is not None:
            user.gender = payload.gender
        if payload.birthday is not None:
            user.birthday = payload.birthday
        if payload.phone_number is not None:
            user.phone_number = payload.phone_number
        if payload.address is not None:
            user.address = payload.address

        user.updated_at = datetime.now(UTC)
        updated = await self._user_repo.update(user)
        return _to_user_res(updated)

    async def list_users(self) -> list[User]:
        records = await self._user_repo.list_all()
        return [_to_user(record) for record in records]

    async def create_user(self, payload: UserReq) -> User:
        normalized_email = str(payload.email).lower()
        existing = await self._user_repo.find_by_email(normalized_email)
        if existing is not None:
            raise BadRequestError(
                "Gagal menambahkan user. Email sudah terdaftar!",
                code=ResponseCode.VALIDATION_ERROR,
            )

        now = datetime.now(UTC)
        password_hash = await hash_password_async(normalized_email)
        created = await self._user_repo.create(
            UserRecord(
                id=generate_uuid7(),
                first_name=payload.first_name,
                last_name=payload.last_name,
                email=normalized_email,
                password_hash=password_hash,
                gender=None,
                birthday=None,
                phone_number="",
                address="",
                role=payload.role,
                status=payload.status,
                created_at=now,
                updated_at=now,
            )
        )
        return _to_user(created)

    async def get_user_by_id(self, user_id: UUID) -> User:
        user = await self._user_repo.find_by_id(user_id)
        if user is None:
            raise NotFoundError("Data tidak ditemukan")
        return _to_user(user)

    async def update_user(self, user_id: UUID, payload: UserUpdate) -> User:
        user = await self._user_repo.find_by_id(user_id)
        if user is None:
            raise NotFoundError("Data tidak ditemukan.")

        if payload.email is not None:
            normalized_email = str(payload.email).lower()
            if normalized_email != user.email.lower():
                existing = await self._user_repo.find_by_email(normalized_email)
                if existing is not None:
                    raise BadRequestError(
                        "Gagal memperbarui user. Email sudah terdaftar!",
                        code=ResponseCode.VALIDATION_ERROR,
                    )
                user.email = normalized_email

        if payload.first_name is not None:
            user.first_name = payload.first_name
        if payload.last_name is not None:
            user.last_name = payload.last_name
        if payload.role is not None:
            user.role = payload.role
        if payload.status is not None:
            user.status = payload.status

        user.birthday = payload.birthday
        user.phone_number = payload.phone_number
        user.address = payload.address
        user.updated_at = datetime.now(UTC)
        updated = await self._user_repo.update(user)
        return _to_user(updated)

    async def delete_user(self, user_id: UUID) -> User:
        deleted = await self._user_repo.delete(user_id)
        if deleted is None:
            raise NotFoundError("Data tidak ditemukan")
        return _to_user(deleted)

    async def reset_user_password(self, user_id: UUID) -> User:
        user = await self._user_repo.find_by_id(user_id)
        if user is None:
            raise NotFoundError("Data tidak ditemukan")

        now = datetime.now(UTC)
        user.password_hash = await hash_password_async(user.email)
        user.updated_at = now
        updated = await self._user_repo.update(user)
        await self._token_repo.revoke_all_for_user(updated.id, now)
        if self._notification_service is not None:
            event_at = now.isoformat().replace("+00:00", "Z")
            await self._notification_service.send_system_notification(
                user_id=updated.id,
                notif_type="password_reset",
                title="Password Direset oleh Admin",
                body="Password akun Anda telah direset oleh administrator.",
                data={"event_at": event_at, "source": "admin"},
            )
        return _to_user(updated)
