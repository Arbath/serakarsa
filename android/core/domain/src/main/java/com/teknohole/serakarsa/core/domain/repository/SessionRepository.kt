package com.teknohole.serakarsa.core.domain.repository

import com.teknohole.serakarsa.core.common.error.Error
import com.teknohole.serakarsa.core.common.result.Resource

interface SessionRepository {
    suspend fun logout(refreshToken: String): Resource<Unit, Error>
}