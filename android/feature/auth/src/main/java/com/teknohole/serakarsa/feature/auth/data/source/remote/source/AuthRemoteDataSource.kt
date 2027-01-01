package com.teknohole.serakarsa.feature.auth.data.source.remote.source

import com.teknohole.serakarsa.core.common.error.NetworkError
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.feature.auth.data.source.remote.dto.LoginRequestDto
import com.teknohole.serakarsa.feature.auth.data.source.remote.dto.LoginResponseDto
import com.teknohole.serakarsa.feature.auth.data.source.remote.dto.RegisterRequestDto
import com.teknohole.serakarsa.feature.auth.data.source.remote.dto.RegisterResponseDto
import com.teknohole.serakarsa.feature.auth.data.source.remote.dto.RequestOtpRequestDto
import com.teknohole.serakarsa.feature.auth.data.source.remote.dto.ResetPasswordRequestDto
import com.teknohole.serakarsa.feature.auth.data.source.remote.dto.VerifyOtpRequestDto
import com.teknohole.serakarsa.feature.auth.data.source.remote.dto.VerifyRegisterRequestDto
import com.teknohole.serakarsa.core.network.model.BaseResponse

interface AuthRemoteDataSource {
    suspend fun login(request: LoginRequestDto): Resource<BaseResponse<LoginResponseDto>, NetworkError>
    suspend fun register(request: RegisterRequestDto): Resource<BaseResponse<RegisterResponseDto>, NetworkError>
    suspend fun verifyRegistration(request: VerifyRegisterRequestDto): Resource<BaseResponse<LoginResponseDto>, NetworkError>

    suspend fun requestOtp(request: RequestOtpRequestDto): Resource<BaseResponse<Unit>, NetworkError>
    suspend fun verifyOtp(request: VerifyOtpRequestDto): Resource<BaseResponse<Unit>, NetworkError>
    suspend fun resetPassword(request: ResetPasswordRequestDto): Resource<BaseResponse<Unit>, NetworkError>
}