package com.teknohole.feature.auth.domain.repository

import com.teknohole.core.common.error.Error
import com.teknohole.core.common.result.Resource
import com.teknohole.feature.auth.domain.model.OtpEvent
import com.teknohole.feature.auth.domain.model.RegisterParam
import com.teknohole.feature.auth.domain.model.ResetPasswordParam
import com.teknohole.feature.auth.domain.model.VerifyOtpParam

interface AuthRepository {
    suspend fun login(
        identifier: String,
        password: String
    ): Resource<Unit, Error>

    suspend fun register(param: RegisterParam): Resource<String, Error>
    suspend fun requestOtp(
        email: String,
        event: OtpEvent
    ): Resource<Unit, Error>

    suspend fun verifyOtp(param: VerifyOtpParam): Resource<Unit, Error>
    suspend fun resetPassword(param: ResetPasswordParam): Resource<Unit, Error>
}

