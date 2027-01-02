package com.teknohole.serakarsa.feature.auth.domain.usecase

import com.teknohole.serakarsa.core.common.error.Error
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject

class VerifyRegisterOtpUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(registrationId: String, otp: String): Resource<Unit, Error> {
        return repository.verifyRegistration(registrationId, otp)
    }
}
