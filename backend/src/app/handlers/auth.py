from typing import Annotated

from fastapi import Depends, Request, status
from fastapi.responses import JSONResponse

from app.dependencies import get_auth_service, get_current_user
from app.domain.auth import AuthServiceProtocol
from app.models.auth import (
    AuthenticatedUser,
    LoginReq,
    LoginResInactive,
    OtpReq,
    RefreshTokenReq,
    RegisterReq,
    RegisterVerify,
    ResetPassword,
    VerifyOtpReq,
)
from app.models.enums import ResponseCode
from app.utils.response import build_response


async def register_handler(
    request: Request,
    payload: RegisterReq,
    auth_service: Annotated[AuthServiceProtocol, Depends(get_auth_service)],
) -> JSONResponse:
    """Register a new inactive user and dispatch a registration OTP."""
    result = await auth_service.register(payload)
    return build_response(
        request,
        status_code=status.HTTP_202_ACCEPTED,
        code=ResponseCode.OTP_SEND,
        message=f"OTP will be sent to {result.email}",
        data=result,
    )


async def register_verify_handler(
    request: Request,
    payload: RegisterVerify,
    auth_service: Annotated[AuthServiceProtocol, Depends(get_auth_service)],
) -> JSONResponse:
    """Verify registration OTP, activate user, and return session tokens."""
    result = await auth_service.verify_registration(payload)
    return build_response(
        request,
        status_code=status.HTTP_200_OK,
        code=ResponseCode.SUCCESS,
        message="Success",
        data=result,
    )


async def login_handler(
    request: Request,
    payload: LoginReq,
    auth_service: Annotated[AuthServiceProtocol, Depends(get_auth_service)],
) -> JSONResponse:
    """Authenticate a user with email and password."""
    result = await auth_service.login(payload)
    if isinstance(result, LoginResInactive):
        return build_response(
            request,
            status_code=status.HTTP_202_ACCEPTED,
            code=ResponseCode.SUCCESS,
            message="Please complete your registration!",
            data=result,
        )
    return build_response(
        request,
        status_code=status.HTTP_200_OK,
        code=ResponseCode.SUCCESS,
        message="Success",
        data=result,
    )


async def logout_handler(
    request: Request,
    payload: RefreshTokenReq,
    current_user: Annotated[AuthenticatedUser, Depends(get_current_user)],
    auth_service: Annotated[AuthServiceProtocol, Depends(get_auth_service)],
) -> JSONResponse:
    """Revoke the caller's refresh token."""
    await auth_service.logout(payload, current_user)
    return build_response(
        request,
        status_code=status.HTTP_200_OK,
        code=ResponseCode.SUCCESS,
        message="Logout successfully!",
        data=None,
    )


async def refresh_handler(
    request: Request,
    payload: RefreshTokenReq,
    auth_service: Annotated[AuthServiceProtocol, Depends(get_auth_service)],
) -> JSONResponse:
    """Rotate a valid refresh token for a fresh token pair."""
    result = await auth_service.refresh(payload)
    return build_response(
        request,
        status_code=status.HTTP_200_OK,
        code=ResponseCode.SUCCESS,
        message="Refresh successfully!",
        data=result,
    )


async def reset_password_verify_handler(
    request: Request,
    payload: ResetPassword,
    auth_service: Annotated[AuthServiceProtocol, Depends(get_auth_service)],
) -> JSONResponse:
    """Verify a reset-password OTP, update password, and return fresh tokens."""
    result = await auth_service.reset_password_verify(payload)
    return build_response(
        request,
        status_code=status.HTTP_200_OK,
        code=ResponseCode.SUCCESS,
        message="Reset password successfully",
        data=result,
    )


async def request_otp_handler(
    request: Request,
    payload: OtpReq,
    auth_service: Annotated[AuthServiceProtocol, Depends(get_auth_service)],
) -> JSONResponse:
    """Request a rate-limited OTP for registration or password reset."""
    result = await auth_service.request_otp(payload)
    return build_response(
        request,
        status_code=status.HTTP_200_OK,
        code=ResponseCode.SUCCESS,
        message="Success",
        data=result,
    )


async def verify_otp_handler(
    request: Request,
    payload: VerifyOtpReq,
    auth_service: Annotated[AuthServiceProtocol, Depends(get_auth_service)],
) -> JSONResponse:
    """Check an OTP without consuming it."""
    result = await auth_service.verify_otp(payload)
    return build_response(
        request,
        status_code=status.HTTP_200_OK,
        code=ResponseCode.SUCCESS,
        message="Success",
        data=result,
    )
