package com.teknohole.core.domain.repository

import com.teknohole.core.common.error.Error
import com.teknohole.core.common.result.Resource
import com.teknohole.core.domain.model.UpdateProfileRequest
import com.teknohole.core.domain.model.User
import kotlinx.coroutines.flow.StateFlow

interface UserGlobalRepository {
    val userState: StateFlow<Resource<User, Error>?>

    suspend fun getUser()
    suspend fun getCredit()
    suspend fun updateUser(request: UpdateProfileRequest): Resource<User, Error>

    fun clearUser()
}