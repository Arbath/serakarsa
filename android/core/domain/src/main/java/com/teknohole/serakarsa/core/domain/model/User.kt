package com.teknohole.serakarsa.core.domain.model

import com.teknohole.serakarsa.core.common.domain.Gender
import java.util.Date

data class User(
    val id: String,
    val firstName: String,
    val lastName: String,
    val gender: Gender,
    val birthday: Date,
    val email: String,
    val phoneNumber: String,
    val credit: Int,
    val role: String,
    val status: UserStatus,
    val address: String?,
    val profilePicture: String?
)

enum class UserStatus {
    ACTIVE, INACTIVE, BANNED
}

val DummyUser = User(
    id = "1",
    firstName = "Ariya",
    lastName = "Duta",
    gender = Gender.MALE,
    birthday = Date(2001, 4, 12),
    email = "testing@gmail.com",
    phoneNumber = "+628367382673",
    credit = 100000,
    role = "user",
    status = UserStatus.ACTIVE,
    address = "indonesia",
    profilePicture = null
)
