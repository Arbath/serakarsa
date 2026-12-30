package com.teknohole.core.domain.usecase.user

import com.teknohole.core.common.error.Error
import com.teknohole.core.common.result.Resource
import com.teknohole.core.domain.model.User
import com.teknohole.core.domain.repository.UserGlobalRepository
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

class GetUserUseCase @Inject constructor(
    private val repository: UserGlobalRepository
) {
    val userState: StateFlow<Resource<User, Error>?> = repository.userState

    suspend fun refreshUser() = repository.getUser()
}