package com.teknohole.serakarsa.feature.auth.data.source.remote.source

import com.teknohole.serakarsa.core.common.di.IoDispatcher
import com.teknohole.serakarsa.core.common.error.NetworkError
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.common.utils.safeApiCall
import com.teknohole.serakarsa.feature.auth.data.source.remote.api.AuthApiService
import com.teknohole.serakarsa.feature.auth.data.source.remote.dto.LoginRequestDto
import com.teknohole.serakarsa.feature.auth.data.source.remote.dto.LoginResponseDto
import com.teknohole.serakarsa.feature.auth.data.source.remote.dto.RegisterRequestDto
import com.teknohole.serakarsa.feature.auth.data.source.remote.dto.RegisterResponseDto
import com.teknohole.serakarsa.feature.auth.data.source.remote.dto.RequestOtpRequestDto
import com.teknohole.serakarsa.feature.auth.data.source.remote.dto.ResetPasswordRequestDto
import com.teknohole.serakarsa.feature.auth.data.source.remote.dto.VerifyOtpRequestDto
import com.teknohole.serakarsa.feature.auth.data.source.remote.dto.VerifyRegisterRequestDto
import com.teknohole.serakarsa.core.network.model.BaseResponse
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

    override suspend fun verifyRegistration(
        request: VerifyRegisterRequestDto
    ): Resource<BaseResponse<LoginResponseDto>, NetworkError> = safeApiCall(ioDispatcher) {
        apiService.verifyRegistration(request)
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