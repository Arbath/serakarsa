package com.teknohole.serakarsa.feature.auth.domain.repository

import com.teknohole.serakarsa.core.common.error.Error
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.feature.auth.domain.model.LoginResult
import com.teknohole.serakarsa.feature.auth.domain.model.OtpEvent
import com.teknohole.serakarsa.feature.auth.domain.model.RegisterParam
import com.teknohole.serakarsa.feature.auth.domain.model.ResetPasswordParam
import com.teknohole.serakarsa.feature.auth.domain.model.VerifyOtpParam

interface AuthRepository {
    suspend fun login(
        identifier: String,
        password: String
    ): Resource<LoginResult, Error>

    suspend fun register(param: RegisterParam): Resource<String, Error>
    suspend fun requestOtp(
        email: String,
        event: OtpEvent
    ): Resource<Unit, Error>

    suspend fun verifyRegistration(registrationId: String, otp: String): Resource<Unit, Error>
    suspend fun verifyOtp(param: VerifyOtpParam): Resource<Unit, Error>
    suspend fun resetPassword(param: ResetPasswordParam): Resource<Unit, Error>
}
