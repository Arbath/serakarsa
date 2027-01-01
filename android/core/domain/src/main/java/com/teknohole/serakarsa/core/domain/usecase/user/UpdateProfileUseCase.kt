package com.teknohole.serakarsa.core.domain.usecase.user

import com.teknohole.serakarsa.core.common.error.Error
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.domain.model.UpdateProfileRequest
import com.teknohole.serakarsa.core.domain.model.User
import com.teknohole.serakarsa.core.domain.repository.UserGlobalRepository
import javax.inject.Inject

class UpdateProfileUseCase @Inject constructor(
    private val repository: UserGlobalRepository
) {
    suspend operator fun invoke(request: UpdateProfileRequest): Resource<User, Error> {
        return repository.updateUser(request)
    }
}
