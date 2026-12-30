package com.teknohole.feature.auth.domain.usecase

import com.teknohole.core.common.error.Error
import com.teknohole.core.common.result.Resource
import com.teknohole.feature.auth.domain.model.ResetPasswordParam
import com.teknohole.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject

class ResetPasswordUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(param: ResetPasswordParam): Resource<Unit, Error> {
        return repository.resetPassword(param)
    }
}