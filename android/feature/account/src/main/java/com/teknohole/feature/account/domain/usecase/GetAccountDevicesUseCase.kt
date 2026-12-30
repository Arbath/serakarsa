package com.teknohole.feature.account.domain.usecase

import com.teknohole.core.common.error.Error
import com.teknohole.core.common.result.Resource
import com.teknohole.core.domain.repository.UserDevice
import com.teknohole.feature.account.domain.repository.AccountRepository
import javax.inject.Inject

class GetAccountDevicesUseCase @Inject constructor(
    private val repository: AccountRepository
) {
    suspend operator fun invoke(): Resource<List<UserDevice>, Error> = repository.getDevices()
}

class DeleteAccountDeviceUseCase @Inject constructor(
    private val repository: AccountRepository
) {
    suspend operator fun invoke(device: UserDevice): Resource<Unit, Error> =
        repository.deleteDevice(device)
}