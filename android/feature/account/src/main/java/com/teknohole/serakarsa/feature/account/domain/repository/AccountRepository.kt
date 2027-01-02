package com.teknohole.serakarsa.feature.account.domain.repository

import com.teknohole.serakarsa.core.common.error.Error
import com.teknohole.serakarsa.core.common.result.Resource

interface AccountRepository {
    suspend fun logout(): Resource<Unit, Error>
}
