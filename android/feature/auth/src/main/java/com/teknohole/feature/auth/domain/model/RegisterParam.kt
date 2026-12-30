package com.teknohole.feature.auth.domain.model

import com.teknohole.core.common.domain.Gender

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
