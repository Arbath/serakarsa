package com.teknohole.serakarsa.feature.account.domain.usecase

import com.teknohole.serakarsa.core.common.error.Error
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.domain.repository.UserDevice
import com.teknohole.serakarsa.feature.account.domain.repository.AccountRepository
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