package com.teknohole.feature.auth.domain.usecase

import com.teknohole.core.common.error.Error
import com.teknohole.core.common.result.Resource
import com.teknohole.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject


class LoginUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(identifier: String, password: String): Resource<Unit, Error> {
        return repository.login(identifier, password)
    }
}