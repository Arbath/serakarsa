from app.models.enums import ResponseCode


class AppError(Exception):
    """Base domain exception translated to a standard WebResponse error."""

    def __init__(
        self,
        *,
        status_code: int,
        code: ResponseCode,
        message: str,
        errors: dict[str, object] | list[object] | str | None = None,
    ) -> None:
        super().__init__(message)
        self.status_code = status_code
        self.code = code
        self.message = message
        self.errors = errors


class BadRequestError(AppError):
    """Raised when a client request violates business rules."""

    def __init__(
        self,
        message: str,
        *,
        code: ResponseCode = ResponseCode.VALIDATION_ERROR,
        errors: dict[str, object] | list[object] | str | None = None,
    ) -> None:
        super().__init__(status_code=400, code=code, message=message, errors=errors)


class UnauthorizedError(AppError):
    """Raised when authentication credentials are missing, invalid, or expired."""

    def __init__(
        self,
        message: str,
        *,
        code: ResponseCode = ResponseCode.AUTH_INVALID_CREDENTIALS,
    ) -> None:
        super().__init__(status_code=401, code=code, message=message)


class ForbiddenError(AppError):
    """Raised when the authenticated actor lacks required permissions."""

    def __init__(
        self,
        message: str,
        *,
        code: ResponseCode = ResponseCode.PERMISSION_DENIED,
    ) -> None:
        super().__init__(status_code=403, code=code, message=message)


class NotFoundError(AppError):
    """Raised when a requested resource does not exist."""

    def __init__(
        self,
        message: str = "Data tidak ditemukan",
        *,
        code: ResponseCode = ResponseCode.NOT_FOUND,
    ) -> None:
        super().__init__(status_code=404, code=code, message=message)


class ConflictError(AppError):
    """Raised when a request conflicts with current resource or run state."""

    def __init__(
        self,
        message: str = "Permintaan sedang diproses",
        *,
        code: ResponseCode = ResponseCode.CONFLICT,
    ) -> None:
        super().__init__(status_code=409, code=code, message=message)
