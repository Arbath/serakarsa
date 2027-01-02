package com.teknohole.serakarsa.core.data.mapper

import com.teknohole.serakarsa.core.common.domain.toGender
import com.teknohole.serakarsa.core.data.source.remote.dto.auth.UpdateProfileRequestDto
import com.teknohole.serakarsa.core.data.source.remote.dto.auth.UserResponseDto
import com.teknohole.serakarsa.core.domain.model.UpdateProfileRequest
import com.teknohole.serakarsa.core.domain.model.User
import com.teknohole.serakarsa.core.domain.model.UserStatus
import java.time.Instant
import java.util.Date

fun UserResponseDto.toDomain(): User {
    return User(
        id = id,
        firstName = firstName,
        lastName = lastName,
        email = email,
        role = role,
        gender = gender.toGender(),
        birthday = Date.from(Instant.parse(birthday)),
        phoneNumber = phoneNumber,
        credit = credit,
        status = status.toUserStatus(),
        address = address,
        profilePicture = null
    )
}

fun String.toUserStatus(): UserStatus {
    return when (this) {
        "active" -> UserStatus.ACTIVE
        "inactive" -> UserStatus.INACTIVE
        "banned" -> UserStatus.BANNED
        else -> UserStatus.INACTIVE
    }
}

fun UpdateProfileRequest.toDto(): UpdateProfileRequestDto {
    return UpdateProfileRequestDto(
        firstName = firstName,
        lastName = lastName,
        gender = gender.value,
        birthday = birthday.toInstant().toString(),
        email = email,
        phoneNumber = phoneNumber,
        address = address
    )
}

