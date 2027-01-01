package com.teknohole.serakarsa.core.domain.usecase.iot

import com.teknohole.serakarsa.core.common.error.Error
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.domain.model.ServiceStatus
import com.teknohole.serakarsa.core.domain.repository.GlobalIotReadOnlyRepository
import javax.inject.Inject

class CheckIotServiceStatusUseCase @Inject constructor(
    private val repository: GlobalIotReadOnlyRepository
) {
    suspend operator fun invoke(): Resource<ServiceStatus, Error> {
        return repository.checkIotServiceStatus()
    }
}