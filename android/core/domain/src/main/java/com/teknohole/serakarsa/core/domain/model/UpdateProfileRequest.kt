package com.teknohole.serakarsa.core.domain.model

import com.teknohole.serakarsa.core.common.domain.Gender
import java.util.Date

data class UpdateProfileRequest(
    val firstName: String,
    val lastName: String,
    val gender: Gender,
    val birthday: Date,
    val email: String,
    val phoneNumber: String,
    val address: String?
)
