from datetime import UTC, datetime
from uuid import UUID

from app.config import Settings
from app.domain.entities import TokenRecord, UserRecord
from app.domain.exceptions import (
    BadRequestError,
    ForbiddenError,
    NotFoundError,
    UnauthorizedError,
)
from app.domain.notification import NotificationServiceProtocol
from app.domain.otp import OtpSenderProtocol, OtpStoreProtocol
from app.domain.repositories import TokenRepositoryProtocol, UserRepositoryProtocol
from app.models.auth import (
    AuthenticatedUser,
    LoginReq,
    LoginRes,
    LoginResInactive,
    OtpReq,
    OtpRes,
    RefreshTokenReq,
    RegisterReq,
    RegisterRes,
    RegisterVerify,
    ResetPassword,
    VerifyOtpReq,
    VerifyOtpRes,
)
from app.models.enums import EventOtp, ResponseCode, RoleUsers, StatusUsers
from app.models.user import User, UserInactive
from app.utils.security import (
    create_access_token,
    create_refresh_token,
    decode_jwt_token,
    generate_otp_code,
    hash_password_async,
    hash_token,
    verify_password_async,
)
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


def _to_user_inactive(record: UserRecord) -> UserInactive:
    return UserInactive(
        registration_id=record.id,
        first_name=record.first_name,
        last_name=record.last_name,
        email=record.email,
        role=record.role,
        status=record.status,
    )


def _registration_otp_key(registration_id: UUID) -> str:
    return f"otp:registration:{registration_id}"


def _reset_password_otp_key(email: str) -> str:
    return f"otp:reset_password:{email.lower()}"


def _otp_rate_limit_key(event: EventOtp, email: str) -> str:
    return f"otp:rate:{event.value.lower()}:{email.lower()}"


class AuthService:
    """Business logic for authentication, JWT sessions, and Redis-backed OTP flows."""

    def __init__(
        self,
        *,
        settings: Settings,
        user_repo: UserRepositoryProtocol,
        token_repo: TokenRepositoryProtocol,
        otp_store: OtpStoreProtocol,
        otp_sender: OtpSenderProtocol,
        notification_service: NotificationServiceProtocol | None = None,
    ) -> None:
        self._settings = settings
        self._user_repo = user_repo
        self._token_repo = token_repo
        self._otp_store = otp_store
        self._otp_sender = otp_sender
        self._notification_service = notification_service

    async def _issue_session_tokens(self, user: UserRecord) -> LoginRes:
        access_token = create_access_token(
            user_id=user.id,
            email=user.email,
            role=user.role,
            settings=self._settings,
        )
        refresh_token, expires_at = create_refresh_token(
            user_id=user.id,
            settings=self._settings,
        )
        now = datetime.now(UTC)
        await self._token_repo.create(
            TokenRecord(
                id=generate_uuid7(),
                user_id=user.id,
                token_hash=hash_token(refresh_token),
                expires_at=expires_at,
                revoked_at=None,
                created_at=now,
            )
        )
        return LoginRes(
            access_token=access_token,
            refresh_token=refresh_token,
            user=_to_user(user),
        )

    async def register(self, payload: RegisterReq) -> RegisterRes:
        if payload.password != payload.verify_password:
            raise BadRequestError(
                "Password did't match!",
                code=ResponseCode.VALIDATION_ERROR,
            )

        normalized_email = str(payload.email).lower()
        existing = await self._user_repo.find_by_email(normalized_email)
        if existing is not None:
            raise BadRequestError(
                "Email already exists!",
                code=ResponseCode.EMAIL_ALREADY_EXISTS,
            )

        now = datetime.now(UTC)
        password_hash = await hash_password_async(payload.password)
        created = await self._user_repo.create(
            UserRecord(
                id=generate_uuid7(),
                first_name=payload.first_name,
                last_name=payload.last_name,
                email=normalized_email,
                password_hash=password_hash,
                gender=payload.gender,
                birthday=payload.birthday,
                phone_number="",
                address="",
                role=RoleUsers.USER,
                status=StatusUsers.INACTIVE,
                created_at=now,
                updated_at=now,
            )
        )

        otp = generate_otp_code()
        await self._otp_store.store_otp(
            _registration_otp_key(created.id),
            otp,
            ttl_seconds=self._settings.otp_expire_seconds,
        )
        await self._otp_sender.send_otp(created.email, otp, EventOtp.REGISTRATION_NEW_USER)

        return RegisterRes(
            first_name=created.first_name,
            last_name=created.last_name,
            email=created.email,
            gender=payload.gender,
            birthday=payload.birthday,
            registration_id=created.id,
        )

    async def verify_registration(self, payload: RegisterVerify) -> LoginRes:
        user = await self._user_repo.find_by_id(payload.registration_id)
        if user is None:
            raise NotFoundError("Data tidak ditemukan")
        if user.status != StatusUsers.INACTIVE:
            raise ForbiddenError("This account already registered!")

        result = await self._otp_store.consume_otp(
            _registration_otp_key(payload.registration_id),
            payload.otp,
        )
        if result == "expired":
            raise BadRequestError(
                "OTP has expired or does not exist!",
                code=ResponseCode.INVALID_OTP,
            )
        if result == "invalid":
            raise BadRequestError(
                "Invalid OTP code!",
                code=ResponseCode.INVALID_OTP,
            )

        user.status = StatusUsers.ACTIVE
        user.updated_at = datetime.now(UTC)
        activated = await self._user_repo.update(user)
        return await self._issue_session_tokens(activated)

    async def login(self, payload: LoginReq) -> LoginRes | LoginResInactive:
        user = await self._user_repo.find_by_email(str(payload.identifier).lower())
        if user is None:
            raise UnauthorizedError("Invalid email or password")

        is_valid_password = await verify_password_async(payload.password, user.password_hash)
        if not is_valid_password:
            raise UnauthorizedError("Invalid email or password")

        if user.status == StatusUsers.BANNED:
            raise UnauthorizedError("This account has banned!")

        if user.status == StatusUsers.INACTIVE:
            return LoginResInactive(
                access_token=None,
                refresh_token=None,
                user=_to_user_inactive(user),
            )

        result = await self._issue_session_tokens(user)
        if self._notification_service is not None:
            event_at = datetime.now(UTC).isoformat().replace("+00:00", "Z")
            await self._notification_service.send_system_notification(
                user_id=user.id,
                notif_type="login_alert",
                title="Login Baru Terdeteksi",
                body="Akun Anda baru saja berhasil login.",
                data={"event_at": event_at},
            )
        return result

    async def logout(self, payload: RefreshTokenReq, actor: AuthenticatedUser) -> None:
        claims = decode_jwt_token(
            payload.refresh_token,
            settings=self._settings,
            expected_type="refresh",
        )
        if claims.user_id != actor.user_id:
            raise UnauthorizedError("Invalid token")

        stored = await self._token_repo.find_by_token_hash(hash_token(payload.refresh_token))
        if stored is None or stored.user_id != actor.user_id or stored.revoked_at is not None:
            raise UnauthorizedError("Invalid token")

        await self._token_repo.revoke(stored.id, datetime.now(UTC))

    async def refresh(self, payload: RefreshTokenReq) -> LoginRes:
        claims = decode_jwt_token(
            payload.refresh_token,
            settings=self._settings,
            expected_type="refresh",
        )
        stored = await self._token_repo.find_by_token_hash(hash_token(payload.refresh_token))
        now = datetime.now(UTC)
        if stored is None or stored.revoked_at is not None:
            raise UnauthorizedError("Refresh token has been revoked")
        if stored.expires_at <= now:
            raise UnauthorizedError("Token has expired", code=ResponseCode.AUTH_TOKEN_EXPIRED)

        user = await self._user_repo.find_by_id(claims.user_id)
        if user is None:
            raise UnauthorizedError("Invalid token")
        if user.status == StatusUsers.BANNED:
            raise UnauthorizedError("This account has banned!")
        if user.status == StatusUsers.INACTIVE:
            raise UnauthorizedError("This account is not active!")

        await self._token_repo.revoke(stored.id, now)
        result = await self._issue_session_tokens(user)
        if self._notification_service is not None:
            event_at = datetime.now(UTC).isoformat().replace("+00:00", "Z")
            await self._notification_service.send_system_notification(
                user_id=user.id,
                notif_type="login_alert",
                title="Login Baru Terdeteksi",
                body="Akun Anda baru saja berhasil login.",
                data={"event_at": event_at},
            )
        return result

    async def reset_password_verify(self, payload: ResetPassword) -> LoginRes:
        if payload.new_password != payload.verify_password:
            raise UnauthorizedError("Password did't match!")

        normalized_email = str(payload.email).lower()
        user = await self._user_repo.find_by_email(normalized_email)
        if user is None:
            raise NotFoundError("User not found!")
        if user.status == StatusUsers.BANNED:
            raise UnauthorizedError("This account has banned!")
        if user.status == StatusUsers.INACTIVE:
            raise UnauthorizedError("This account is not active!")

        result = await self._otp_store.consume_otp(
            _reset_password_otp_key(normalized_email),
            payload.otp,
        )
        if result == "expired":
            raise BadRequestError(
                "OTP has expired or does not exist!",
                code=ResponseCode.INVALID_OTP,
            )
        if result == "invalid":
            raise BadRequestError(
                "Invalid OTP code!",
                code=ResponseCode.INVALID_OTP,
            )

        now = datetime.now(UTC)
        user.password_hash = await hash_password_async(payload.new_password)
        user.updated_at = now
        updated = await self._user_repo.update(user)
        await self._token_repo.revoke_all_for_user(updated.id, now)
        login_res = await self._issue_session_tokens(updated)
        if self._notification_service is not None:
            event_at = now.isoformat().replace("+00:00", "Z")
            await self._notification_service.send_system_notification(
                user_id=updated.id,
                notif_type="password_reset",
                title="Password Berhasil Direset",
                body="Password akun Anda telah diperbarui melalui verifikasi OTP.",
                data={"event_at": event_at, "source": "self_service"},
            )
        return login_res

    async def request_otp(self, payload: OtpReq) -> OtpRes:
        normalized_email = str(payload.email).lower()
        allowed = await self._otp_store.check_and_increment_rate_limit(
            _otp_rate_limit_key(payload.event, normalized_email),
            max_attempts=self._settings.otp_rate_limit_max_attempts,
            window_seconds=self._settings.otp_rate_limit_window_seconds,
        )
        if not allowed:
            raise BadRequestError(
                "Too many attempts, please try again later.",
                code=ResponseCode.TO_MANY_ATTEMPTS,
            )

        user = await self._user_repo.find_by_email(normalized_email)
        if user is not None:
            if payload.event == EventOtp.REGISTRATION_NEW_USER:
                if user.status == StatusUsers.INACTIVE:
                    otp = generate_otp_code()
                    await self._otp_store.store_otp(
                        _registration_otp_key(user.id),
                        otp,
                        ttl_seconds=self._settings.otp_expire_seconds,
                    )
                    await self._otp_sender.send_otp(user.email, otp, payload.event)
            elif user.status == StatusUsers.ACTIVE:
                otp = generate_otp_code()
                await self._otp_store.store_otp(
                    _reset_password_otp_key(user.email),
                    otp,
                    ttl_seconds=self._settings.otp_expire_seconds,
                )
                await self._otp_sender.send_otp(user.email, otp, payload.event)

        return OtpRes(event=payload.event, send_to=payload.email)

    async def verify_otp(self, payload: VerifyOtpReq) -> VerifyOtpRes:
        normalized_email = str(payload.email).lower()
        if payload.event == EventOtp.REGISTRATION_NEW_USER:
            if payload.registration_id is None:
                raise BadRequestError(
                    "Registration ID is required for registration OTP",
                    code=ResponseCode.VALIDATION_ERROR,
                )
            user = await self._user_repo.find_by_id(payload.registration_id)
            if user is None or user.email.lower() != normalized_email:
                return VerifyOtpRes(is_valid=False)
            is_valid = await self._otp_store.verify_otp(
                _registration_otp_key(payload.registration_id),
                payload.otp,
            )
            return VerifyOtpRes(is_valid=is_valid)

        is_valid = await self._otp_store.verify_otp(
            _reset_password_otp_key(normalized_email),
            payload.otp,
        )
        return VerifyOtpRes(is_valid=is_valid)

    def verify_access_token(self, token: str) -> AuthenticatedUser:
        claims = decode_jwt_token(
            token,
            settings=self._settings,
            expected_type="access",
        )
        if claims.email is None or claims.role is None:
            raise UnauthorizedError("Invalid or expired access token")
        return AuthenticatedUser(
            user_id=claims.user_id,
            email=claims.email,
            role=claims.role,
        )
