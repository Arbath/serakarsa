package com.teknohole.serakarsa.core.domain.usecase.user

import com.teknohole.serakarsa.core.common.error.Error
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.domain.model.User
import com.teknohole.serakarsa.core.domain.repository.UserGlobalRepository
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

class GetUserUseCase @Inject constructor(
    private val repository: UserGlobalRepository
) {
    val userState: StateFlow<Resource<User, Error>?> = repository.userState

    suspend fun refreshUser() = repository.getUser()
}