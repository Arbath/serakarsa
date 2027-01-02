package com.teknohole.serakarsa.core.data.source.remote.source

import com.teknohole.serakarsa.core.common.error.NetworkError
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.data.source.remote.dto.auth.SessionRequestDto
import com.teknohole.serakarsa.core.network.model.BaseResponse

interface SessionRemoteDataSource {
    suspend fun logout(request: SessionRequestDto): Resource<BaseResponse<Unit>, NetworkError>
}