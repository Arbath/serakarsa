package com.teknohole.feature.auth.data.source.remote.source

import com.teknohole.core.common.di.IoDispatcher
import com.teknohole.core.common.error.NetworkError
import com.teknohole.core.common.result.Resource
import com.teknohole.core.common.utils.safeApiCall
import com.teknohole.feature.auth.data.source.remote.api.AuthApiService
import com.teknohole.feature.auth.data.source.remote.dto.LoginRequestDto
import com.teknohole.feature.auth.data.source.remote.dto.LoginResponseDto
import com.teknohole.feature.auth.data.source.remote.dto.RegisterRequestDto
import com.teknohole.feature.auth.data.source.remote.dto.RegisterResponseDto
import com.teknohole.feature.auth.data.source.remote.dto.RequestOtpRequestDto
import com.teknohole.feature.auth.data.source.remote.dto.ResetPasswordRequestDto
import com.teknohole.feature.auth.data.source.remote.dto.VerifyOtpRequestDto
import com.teknohole.network.model.BaseResponse
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Inject

class AuthRemoteDataSourceImpl @Inject constructor(
    private val apiService: AuthApiService,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : AuthRemoteDataSource {
    override suspend fun login(request: LoginRequestDto): Resource<BaseResponse<LoginResponseDto>, NetworkError> {
        return safeApiCall(ioDispatcher, apiCall = { apiService.login(request) })
    }

    override suspend fun register(request: RegisterRequestDto): Resource<BaseResponse<RegisterResponseDto>, NetworkError> {
        return safeApiCall(ioDispatcher) {
            apiService.register(request)
        }
    }

    override suspend fun requestOtp(request: RequestOtpRequestDto): Resource<BaseResponse<Unit>, NetworkError> {
        return safeApiCall(ioDispatcher) {
            apiService.requestOtp(request)
        }
    }

    override suspend fun verifyOtp(request: VerifyOtpRequestDto): Resource<BaseResponse<Unit>, NetworkError> {
        return safeApiCall(ioDispatcher) {
            apiService.verifyOtp(request)
        }
    }

    override suspend fun resetPassword(request: ResetPasswordRequestDto): Resource<BaseResponse<Unit>, NetworkError> {
        return safeApiCall(ioDispatcher) {
            apiService.resetPassword(request)
        }
    }
}