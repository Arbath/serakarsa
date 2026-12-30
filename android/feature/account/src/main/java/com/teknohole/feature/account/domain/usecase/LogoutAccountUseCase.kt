package com.teknohole.feature.account.domain.usecase

import com.teknohole.core.common.error.Error
import com.teknohole.core.common.result.Resource
import com.teknohole.feature.account.domain.repository.AccountRepository
import javax.inject.Inject

class LogoutAccountUseCase @Inject constructor(
    private val repository: AccountRepository
) {
    suspend operator fun invoke(): Resource<Unit, Error> {
        return repository.logout()
    }
}
