package com.teknohole.feature.auth.domain.usecase

import com.teknohole.core.common.error.Error
import com.teknohole.core.common.result.Resource
import com.teknohole.feature.auth.domain.model.OtpEvent
import com.teknohole.feature.auth.domain.model.VerifyOtpParam
import com.teknohole.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject

class VerifyRegisterOtpUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(
        email: String,
        registrationId: String,
        otp: String
    ): Resource<Unit, Error> {

        val param = VerifyOtpParam(
            email = email,
            event = OtpEvent.REGISTER,
            otp = otp,
            registrationId = registrationId
        )
        return repository.verifyOtp(param)
    }

}