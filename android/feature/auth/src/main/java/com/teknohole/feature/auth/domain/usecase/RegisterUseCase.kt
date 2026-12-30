package com.teknohole.feature.auth.domain.usecase

import com.teknohole.core.common.error.Error
import com.teknohole.core.common.result.Resource
import com.teknohole.feature.auth.domain.model.RegisterParam
import com.teknohole.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject

class RegisterUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(param: RegisterParam): Resource<String, Error> {
        return repository.register(param)
    }
}
