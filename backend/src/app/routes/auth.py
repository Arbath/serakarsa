from typing import Any

from fastapi import APIRouter, status

from app.handlers.auth import (
    login_handler,
    logout_handler,
    refresh_handler,
    register_handler,
    register_verify_handler,
    request_otp_handler,
    reset_password_verify_handler,
    verify_otp_handler,
)
from app.models.auth import LoginRes, LoginResInactive, OtpRes, RegisterRes, VerifyOtpRes
from app.models.common import WebResponse

router = APIRouter(prefix="/api/auth", tags=["Auth"])

_ERROR_MODEL = WebResponse[None]


def _err(description: str) -> dict[str, Any]:
    return {"model": _ERROR_MODEL, "description": description}


router.add_api_route(
    "/register",
    register_handler,
    methods=["POST"],
    status_code=status.HTTP_202_ACCEPTED,
    response_model=WebResponse[RegisterRes],
    summary="Register a new user",
    description=(
        "Creates an inactive user and dispatches a 6-digit OTP stored in Redis (TTL 5 minutes). "
        "Complete registration with `POST /api/auth/register/verify`."
    ),
    responses={
        202: {"model": WebResponse[RegisterRes], "description": "Accepted — OTP dispatched"},
        400: _err("Password mismatch or email already exists"),
        422: _err("Request body failed schema validation"),
    },
)
router.add_api_route(
    "/register/verify",
    register_verify_handler,
    methods=["POST"],
    response_model=WebResponse[LoginRes],
    summary="Verify registration OTP",
    description=(
        "Atomically consumes the registration OTP, activates the user, "
        "and returns HS256 access and refresh tokens."
    ),
    responses={
        200: {"model": WebResponse[LoginRes], "description": "Registration completed"},
        400: _err("Invalid or expired OTP"),
        403: _err("Account already registered"),
        404: _err("User not found"),
        422: _err("Request body failed schema validation"),
    },
)
router.add_api_route(
    "/login",
    login_handler,
    methods=["POST"],
    response_model=WebResponse[LoginRes],
    summary="Login",
    description=(
        "Authenticates with email and password. Returns `200` with tokens for active users, "
        "or `202` with `registration_id` when registration is not yet verified."
    ),
    responses={
        200: {"model": WebResponse[LoginRes], "description": "Login successful"},
        202: {
            "model": WebResponse[LoginResInactive],
            "description": "Registration not completed",
        },
        401: _err("Invalid credentials or banned account"),
        422: _err("Request body failed schema validation"),
    },
)
router.add_api_route(
    "/logout",
    logout_handler,
    methods=["POST"],
    response_model=WebResponse[None],
    summary="Logout",
    description="Revokes the supplied refresh token for the authenticated user.",
    responses={
        200: {"model": WebResponse[None], "description": "Logout successful"},
        401: _err("Missing/invalid Bearer token or invalid refresh token"),
        422: _err("Request body failed schema validation"),
    },
)
router.add_api_route(
    "/refresh",
    refresh_handler,
    methods=["POST"],
    response_model=WebResponse[LoginRes],
    summary="Refresh tokens",
    description=(
        "Rotates a valid refresh token: revokes the old token and returns a new "
        "access and refresh token pair."
    ),
    responses={
        200: {"model": WebResponse[LoginRes], "description": "Tokens refreshed"},
        401: _err("Invalid, expired, or revoked refresh token, or inactive/banned account"),
        422: _err("Request body failed schema validation"),
    },
)
router.add_api_route(
    "/reset-password/verify",
    reset_password_verify_handler,
    methods=["POST"],
    response_model=WebResponse[LoginRes],
    summary="Reset password with OTP",
    description=(
        "Validates password confirmation and atomically consumes the `RESET_PASSWORD` OTP, "
        "updates the password, revokes existing refresh tokens, and returns new tokens."
    ),
    responses={
        200: {"model": WebResponse[LoginRes], "description": "Password reset successful"},
        400: _err("Invalid or expired OTP"),
        401: _err("Password mismatch or inactive/banned account"),
        404: _err("User not found"),
        422: _err("Request body failed schema validation"),
    },
)
router.add_api_route(
    "/otp",
    request_otp_handler,
    methods=["POST"],
    response_model=WebResponse[OtpRes],
    summary="Request an OTP",
    description=(
        "Generates and dispatches a 6-digit OTP stored in Redis (TTL 5 minutes) "
        "with per-email rate limiting."
    ),
    responses={
        200: {"model": WebResponse[OtpRes], "description": "OTP request accepted"},
        400: _err("Rate limited (`TO_MANY_ATTEMPTS`)"),
        422: _err("Request body failed schema validation"),
    },
)
router.add_api_route(
    "/otp/verify",
    verify_otp_handler,
    methods=["POST"],
    response_model=WebResponse[VerifyOtpRes],
    summary="Verify an OTP",
    description="Validates an OTP without consuming it.",
    responses={
        200: {"model": WebResponse[VerifyOtpRes], "description": "Verification result"},
        400: _err("Missing `registration_id` for `REGISTRATION_NEW_USER` event"),
        422: _err("Request body failed schema validation"),
    },
)
