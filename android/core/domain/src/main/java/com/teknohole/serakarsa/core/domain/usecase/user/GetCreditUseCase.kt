package com.teknohole.serakarsa.core.domain.usecase.user

import com.teknohole.serakarsa.core.domain.repository.UserGlobalRepository
import javax.inject.Inject

class GetCreditUseCase @Inject constructor(
    private val repository: UserGlobalRepository
) {
    suspend operator fun invoke() {
        return repository.getCredit()
    }
}