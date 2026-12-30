package com.teknohole.core.navigation

import kotlinx.serialization.Serializable

@Serializable
data object LoginRoute

@Serializable
data object RegisterRoute

@Serializable
data object HomeRoute

@Serializable
data class RegisterOtpRoute(
    val email: String,
    val registrationId: String
)

@Serializable
data object SplashRoute

@Serializable
data class ResetPasswordGraph(
    val email: String? = null,
    val fromAccount: Boolean = false
)

@Serializable
data object RequestPassOtpRoute

@Serializable
data object VerifyPassOtpRoute

@Serializable
data object SetNewPassOtpRoute

@Serializable
data object ResetPassDoneRoute

@Serializable
data class AiChatRoute(
    val userId: String
)

@Serializable
data object IotServiceRoute

@Serializable
data object AccountEditProfileRoute

@Serializable
data class IotDeviceRoute(
    val id: String
)


@Serializable
data class IotScheduleDeviceRelayFormRoute(
    val deviceId: String,
    val scheduleId: String? = null
)

@Serializable
data class TopUpQrisRoute(
    val amount: Long
)

@Serializable
data object NotificationRoute