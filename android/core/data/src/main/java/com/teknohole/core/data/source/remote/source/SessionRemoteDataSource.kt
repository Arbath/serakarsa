package com.teknohole.core.data.source.remote.source

import com.teknohole.core.common.error.NetworkError
import com.teknohole.core.common.result.Resource
import com.teknohole.core.data.source.remote.dto.auth.SessionRequestDto
import com.teknohole.network.model.BaseResponse

interface SessionRemoteDataSource {
    suspend fun logout(request: SessionRequestDto): Resource<BaseResponse<Unit>, NetworkError>
}