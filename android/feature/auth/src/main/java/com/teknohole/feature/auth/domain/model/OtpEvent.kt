package com.teknohole.feature.auth.domain.model

enum class OtpEvent(
    val value: String
) {
    REGISTER("REGISTRATION_NEW_USER"),
    RESET_PASSWORD("RESET_PASSWORD")
}