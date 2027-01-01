package com.teknohole.serakarsa.feature.auth.domain.model

sealed interface LoginResult {
    data object Authenticated : LoginResult
    data class RequiresVerification(val email: String, val registrationId: String) : LoginResult
}
