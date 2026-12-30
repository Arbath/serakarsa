package com.teknohole.core.data.source.remote.source

import com.teknohole.core.common.di.IoDispatcher
import com.teknohole.core.common.error.NetworkError
import com.teknohole.core.common.result.Resource
import com.teknohole.core.common.utils.safeApiCall
import com.teknohole.core.data.source.remote.api.SessionApiService
import com.teknohole.core.data.source.remote.dto.auth.SessionRequestDto
import com.teknohole.network.model.BaseResponse
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Inject

class SessionRemoteDataSourceImpl @Inject constructor(
    private val apiService: SessionApiService,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : SessionRemoteDataSource {
    override suspend fun logout(request: SessionRequestDto): Resource<BaseResponse<Unit>, NetworkError> {
        return safeApiCall(ioDispatcher, apiCall = { apiService.logout(request) })
    }
}