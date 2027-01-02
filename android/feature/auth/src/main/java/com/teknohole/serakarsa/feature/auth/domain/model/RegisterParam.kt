package com.teknohole.serakarsa.feature.auth.domain.model

import com.teknohole.serakarsa.core.common.domain.Gender

data class RegisterParam(
    val firstName: String,
    val lastName: String,
    val gender: Gender,
    val birthday: String,
    val email: String,
    val password: String,
    val verifyPassword: String,
    val address: String
)
