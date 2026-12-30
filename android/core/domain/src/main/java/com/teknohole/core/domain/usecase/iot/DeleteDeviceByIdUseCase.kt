package com.teknohole.core.domain.usecase.iot

import com.teknohole.core.common.error.Error
import com.teknohole.core.common.result.Resource
import com.teknohole.core.domain.repository.GlobalIotManagerRepository
import javax.inject.Inject

class DeleteDeviceByIdUseCase @Inject constructor(
    private val repository: GlobalIotManagerRepository
) {
    suspend operator fun invoke(id: String): Resource<Unit, Error> = repository.deleteDeviceById(id)
}