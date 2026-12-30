package com.teknohole.feature.auth.domain.usecase

import com.teknohole.core.common.error.Error
import com.teknohole.core.common.result.Resource
import com.teknohole.feature.auth.domain.model.OtpEvent
import com.teknohole.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject

class RequestResetPassOtpUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(
        email: String,
    ): Resource<Unit, Error> {
        return repository.requestOtp(email, OtpEvent.RESET_PASSWORD)
    }
}