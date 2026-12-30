package com.teknohole.feature.account.domain.repository

import com.teknohole.core.common.error.Error
import com.teknohole.core.common.result.Resource
import com.teknohole.core.domain.repository.UserDevice

interface AccountRepository {
    suspend fun logout(): Resource<Unit, Error>

    suspend fun getDevices(): Resource<List<UserDevice>, Error>

    suspend fun deleteDevice(device: UserDevice): Resource<Unit, Error>
}
