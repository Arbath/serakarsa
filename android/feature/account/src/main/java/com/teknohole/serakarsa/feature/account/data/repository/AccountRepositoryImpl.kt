package com.teknohole.serakarsa.feature.account.data.repository

import com.teknohole.serakarsa.core.common.error.Error
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.data.push.SessionCleanupManager
import com.teknohole.serakarsa.feature.account.domain.repository.AccountRepository
import javax.inject.Inject

class AccountRepositoryImpl @Inject constructor(
    private val sessions: SessionCleanupManager
) : AccountRepository {
    override suspend fun logout(): Resource<Unit, Error> {
        sessions.logout()
        return Resource.Success(Unit)
    }
}
