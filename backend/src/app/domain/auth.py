from typing import Protocol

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


class AuthServiceProtocol(Protocol):
    """Contract for authentication, token lifecycle, and OTP business logic."""

    async def register(self, payload: RegisterReq) -> RegisterRes: ...

    async def verify_registration(self, payload: RegisterVerify) -> LoginRes: ...

    async def login(self, payload: LoginReq) -> LoginRes | LoginResInactive: ...

    async def logout(self, payload: RefreshTokenReq, actor: AuthenticatedUser) -> None: ...

    async def refresh(self, payload: RefreshTokenReq) -> LoginRes: ...

    async def reset_password_verify(self, payload: ResetPassword) -> LoginRes: ...

    async def request_otp(self, payload: OtpReq) -> OtpRes: ...

    async def verify_otp(self, payload: VerifyOtpReq) -> VerifyOtpRes: ...

    def verify_access_token(self, token: str) -> AuthenticatedUser: ...
