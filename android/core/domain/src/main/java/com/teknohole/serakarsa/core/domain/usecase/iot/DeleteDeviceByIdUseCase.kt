package com.teknohole.serakarsa.core.domain.usecase.iot

import com.teknohole.serakarsa.core.common.error.Error
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.domain.repository.GlobalIotManagerRepository
import javax.inject.Inject

class DeleteDeviceByIdUseCase @Inject constructor(
    private val repository: GlobalIotManagerRepository
) {
    suspend operator fun invoke(id: String): Resource<Unit, Error> = repository.deleteDeviceById(id)
}