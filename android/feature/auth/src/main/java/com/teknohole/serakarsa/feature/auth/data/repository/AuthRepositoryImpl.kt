package com.teknohole.serakarsa.feature.auth.data.repository

import com.teknohole.serakarsa.core.common.error.AuthError
import com.teknohole.serakarsa.core.common.error.Error
import com.teknohole.serakarsa.core.common.error.NetworkError
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.datastore.AuthPreferences
import com.teknohole.serakarsa.core.network.model.BaseResponse
import com.teknohole.serakarsa.feature.auth.data.mapper.toRegisterRequestDto
import com.teknohole.serakarsa.feature.auth.data.mapper.toResetPasswordRequestDto
import com.teknohole.serakarsa.feature.auth.data.mapper.toVerifyOtpRequestDto
import com.teknohole.serakarsa.feature.auth.data.source.remote.dto.LoginRequestDto
import com.teknohole.serakarsa.feature.auth.data.source.remote.dto.LoginResponseDto
import com.teknohole.serakarsa.feature.auth.data.source.remote.dto.RequestOtpRequestDto
import com.teknohole.serakarsa.feature.auth.data.source.remote.dto.VerifyRegisterRequestDto
import com.teknohole.serakarsa.feature.auth.data.source.remote.source.AuthRemoteDataSource
import com.teknohole.serakarsa.feature.auth.domain.model.LoginResult
import com.teknohole.serakarsa.feature.auth.domain.model.OtpEvent
import com.teknohole.serakarsa.feature.auth.domain.model.RegisterParam
import com.teknohole.serakarsa.feature.auth.domain.model.ResetPasswordParam
import com.teknohole.serakarsa.feature.auth.domain.model.VerifyOtpParam
import com.teknohole.serakarsa.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.first

class AuthRepositoryImpl @Inject constructor(
    private val remoteDataSource: AuthRemoteDataSource,
    private val authPreferences: AuthPreferences
) : AuthRepository {
    override suspend fun login(
        identifier: String,
        password: String
    ): Resource<LoginResult, Error> {
        val request = LoginRequestDto(identifier, password)
        return when (val result = remoteDataSource.login(request)) {
            is Resource.Success -> {
                val response = result.data
                if (response.success && response.status == 202) {
                    val user = response.data?.user
                    val email = user?.email
                    val registrationId = user?.registrationId
                    if (user?.status != "inactive" || email.isNullOrBlank() || registrationId.isNullOrBlank()) {
                        return Resource.Error(NetworkError.ApiMessage("Data registrasi tidak lengkap"))
                    }
                    Resource.Success(LoginResult.RequiresVerification(email, registrationId))
                } else {
                    when (val session = saveActiveSession(response)) {
                        is Resource.Success -> Resource.Success(LoginResult.Authenticated)
                        is Resource.Error -> session
                        Resource.Loading -> Resource.Loading
                    }
                }
            }
            is Resource.Error -> Resource.Error(mapAuthError(result.error))
            Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun verifyRegistration(registrationId: String, otp: String): Resource<Unit, Error> {
        val request = VerifyRegisterRequestDto(otp = otp, registrationId = registrationId)
        return when (val result = remoteDataSource.verifyRegistration(request)) {
            is Resource.Success -> saveActiveSession(result.data)
            is Resource.Error -> result
            Resource.Loading -> Resource.Loading
        }
    }

    private suspend fun saveActiveSession(response: BaseResponse<LoginResponseDto>): Resource<Unit, Error> {
        val data = response.data
        val access = data?.accessToken
        val refresh = data?.refreshToken
        if (!response.success || response.status != 200 || data?.user?.status != "active" ||
            access.isNullOrBlank() || refresh.isNullOrBlank()
        ) {
            return Resource.Error(NetworkError.ApiMessage("Sesi login tidak valid. Silakan coba lagi."))
        }
        authPreferences.saveTokens(access, refresh)
        return Resource.Success(Unit)
    }

    override suspend fun register(param: RegisterParam): Resource<String, Error> {
        val request = param.toRegisterRequestDto()
        return when (val result = remoteDataSource.register(request)) {
            is Resource.Success -> {
                val baseResponse = result.data
                val registerData = baseResponse.data
                if (baseResponse.success && registerData != null) {
                    Resource.Success(registerData.registrationId)
                } else {
                    Resource.Error(
                        NetworkError.ApiMessage(
                            baseResponse.message ?: "Registrasi gagal"
                        )
                    )
                }
            }

            is Resource.Error -> Resource.Error(mapAuthError(result.error))
            is Resource.Loading -> Resource.Loading
        }
    }


    override suspend fun requestOtp(
        email: String,
        event: OtpEvent
    ): Resource<Unit, Error> {
        val request = RequestOtpRequestDto(email, event.value)
        return when (val result = remoteDataSource.requestOtp(request)) {
            is Resource.Success -> {
                val baseResponse = result.data
                if (baseResponse.success) {
                    Resource.Success(Unit)
                } else {
                    Resource.Error(
                        NetworkError.ApiMessage(
                            baseResponse.message ?: "Gagal mengirim OTP"
                        )
                    )
                }
            }

            is Resource.Error -> Resource.Error(mapAuthError(result.error))
            Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun verifyOtp(param: VerifyOtpParam): Resource<Unit, Error> {
        val request = param.toVerifyOtpRequestDto()
        return when (val result = remoteDataSource.verifyOtp(request)) {
            is Resource.Success -> {
                val baseResponse = result.data
                if (baseResponse.success) {
                    Resource.Success(Unit)
                } else {
                    Resource.Error(
                        NetworkError.ApiMessage(
                            baseResponse.message ?: "Verifikasi OTP gagal"
                        )
                    )
                }
            }

            is Resource.Error -> Resource.Error(mapAuthError(result.error))
            Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun resetPassword(param: ResetPasswordParam): Resource<Unit, Error> {
        val sessionId = authPreferences.session.first().id
        val request = param.toResetPasswordRequestDto()
        return when (val result = remoteDataSource.resetPassword(request)) {
            is Resource.Success -> {
                val baseResponse = result.data
                if (baseResponse.success) {
                    // Password changed: sesi lama tidak boleh dipakai lagi.
                    sessionId?.let { authPreferences.endSession(it, expired = false) }
                    Resource.Success(Unit)
                } else {
                    Resource.Error(
                        NetworkError.ApiMessage(
                            baseResponse.message ?: "Gagal mereset password"
                        )
                    )
                }
            }

            is Resource.Error -> Resource.Error(mapAuthError(result.error))
            Resource.Loading -> Resource.Loading
        }
    }

    private fun mapAuthError(networkError: NetworkError): Error {
        return when (networkError) {
            is NetworkError.Unauthorized -> AuthError.INVALID_CREDENTIAL
            else -> networkError
        }
    }
}
