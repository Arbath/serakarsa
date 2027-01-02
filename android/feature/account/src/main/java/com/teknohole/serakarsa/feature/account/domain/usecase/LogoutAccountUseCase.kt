package com.teknohole.serakarsa.feature.account.domain.usecase

import com.teknohole.serakarsa.core.common.error.Error
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.feature.account.domain.repository.AccountRepository
import javax.inject.Inject

class LogoutAccountUseCase @Inject constructor(
    private val repository: AccountRepository
) {
    suspend operator fun invoke(): Resource<Unit, Error> {
        return repository.logout()
    }
}
