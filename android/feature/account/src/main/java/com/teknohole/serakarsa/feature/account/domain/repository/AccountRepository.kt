package com.teknohole.serakarsa.feature.account.domain.repository

import com.teknohole.serakarsa.core.common.error.Error
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.domain.repository.UserDevice

interface AccountRepository {
    suspend fun logout(): Resource<Unit, Error>

    suspend fun getDevices(): Resource<List<UserDevice>, Error>

    suspend fun deleteDevice(device: UserDevice): Resource<Unit, Error>
}
