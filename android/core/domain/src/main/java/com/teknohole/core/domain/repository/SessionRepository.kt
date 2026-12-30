package com.teknohole.core.domain.repository

import com.teknohole.core.common.error.Error
import com.teknohole.core.common.result.Resource

interface SessionRepository {
    suspend fun logout(refreshToken: String): Resource<Unit, Error>
}