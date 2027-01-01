package com.teknohole.serakarsa.feature.auth.domain.usecase

import com.teknohole.serakarsa.core.common.error.Error
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.feature.auth.domain.model.LoginResult
import com.teknohole.serakarsa.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject


class LoginUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(identifier: String, password: String): Resource<LoginResult, Error> {
        return repository.login(identifier, password)
    }
}
