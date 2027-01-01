package com.teknohole.serakarsa.feature.auth.domain.usecase

import com.teknohole.serakarsa.core.common.error.Error
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.feature.auth.domain.model.OtpEvent
import com.teknohole.serakarsa.feature.auth.domain.repository.AuthRepository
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