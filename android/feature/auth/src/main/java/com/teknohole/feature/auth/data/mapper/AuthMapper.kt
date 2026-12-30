package com.teknohole.feature.auth.data.mapper

import com.teknohole.feature.auth.data.source.remote.dto.RegisterRequestDto
import com.teknohole.feature.auth.data.source.remote.dto.ResetPasswordRequestDto
import com.teknohole.feature.auth.data.source.remote.dto.VerifyOtpRequestDto
import com.teknohole.feature.auth.domain.model.RegisterParam
import com.teknohole.feature.auth.domain.model.ResetPasswordParam
import com.teknohole.feature.auth.domain.model.VerifyOtpParam


fun RegisterParam.toRegisterRequestDto(): RegisterRequestDto {
    return RegisterRequestDto(
        firstName = firstName,
        lastName = lastName,
        gender = gender.value,
        birthday = birthday,
        email = email,
        password = password,
        verifyPassword = verifyPassword,
        address = address
    )
}

fun VerifyOtpParam.toVerifyOtpRequestDto(): VerifyOtpRequestDto {
    return VerifyOtpRequestDto(
        email = email,
        event = event.value,
        otp = otp,
        registrationId = registrationId
    )
}

fun ResetPasswordParam.toResetPasswordRequestDto(): ResetPasswordRequestDto {
    return ResetPasswordRequestDto(
        email = email,
        newPassword = newPassword,
        verifyPassword = verifyPassword,
        otp = otp
    )
}