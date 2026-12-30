package com.teknohole.core.domain.usecase.user

import com.teknohole.core.common.error.Error
import com.teknohole.core.common.result.Resource
import com.teknohole.core.domain.model.UpdateProfileRequest
import com.teknohole.core.domain.model.User
import com.teknohole.core.domain.repository.UserGlobalRepository
import javax.inject.Inject

class UpdateProfileUseCase @Inject constructor(
    private val repository: UserGlobalRepository
) {
    suspend operator fun invoke(request: UpdateProfileRequest): Resource<User, Error> {
        return repository.updateUser(request)
    }
}
