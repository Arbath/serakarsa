from enum import StrEnum


class RoleUsers(StrEnum):
    """User authorization roles."""

    ADMIN = "admin"
    MODERATOR = "moderator"
    USER = "user"


class StatusUsers(StrEnum):
    """User account lifecycle status."""

    ACTIVE = "active"
    INACTIVE = "inactive"
    BANNED = "banned"


class GenderUsers(StrEnum):
    """User gender values."""

    MALE = "male"
    FEMALE = "female"


class EventOtp(StrEnum):
    """Supported OTP flow events."""

    REGISTRATION_NEW_USER = "REGISTRATION_NEW_USER"
    RESET_PASSWORD = "RESET_PASSWORD"


class AndroidPriority(StrEnum):
    """FCM Android message priority."""

    HIGH = "high"
    NORMAL = "normal"


class RelayStatus(StrEnum):
    """Supported relay actuator command states."""

    ON = "ON"
    OFF = "OFF"


class EnumDays(StrEnum):
    """Days of week used for recurring relay schedules."""

    MONDAY = "Monday"
    TUESDAY = "Tuesday"
    WEDNESDAY = "Wednesday"
    THURSDAY = "Thursday"
    FRIDAY = "Friday"
    SATURDAY = "Saturday"
    SUNDAY = "Sunday"


class ResponseCode(StrEnum):
    """Machine-readable status and error codes defined in OpenAPI."""

    SUCCESS = "SUCCESS"
    REGISTRATION_NOT_COMPLETED = "REGISTRATION_NOT_COMPLETED"
    AUTH_INVALID_CREDENTIALS = "AUTH_INVALID_CREDENTIALS"
    AUTH_TOKEN_EXPIRED = "AUTH_TOKEN_EXPIRED"
    USER_NOT_FOUND = "USER_NOT_FOUND"
    NOT_FOUND = "NOT_FOUND"
    EMAIL_ALREADY_EXISTS = "EMAIL_ALREADY_EXISTS"
    VALIDATION_ERROR = "VALIDATION_ERROR"
    PERMISSION_DENIED = "PERMISSION_DENIED"
    INTERNAL_ERROR = "INTERNAL_ERROR"
    OTP_SEND = "OTP_SEND"
    INVALID_OTP = "INVALID_OTP"
    TO_MANY_ATTEMPTS = "TO_MANY_ATTEMPTS"
    CHAT_IN_PROGRESS = "CHAT_IN_PROGRESS"
    STREAM_ERROR = "STREAM_ERROR"
    CONFLICT = "CONFLICT"
