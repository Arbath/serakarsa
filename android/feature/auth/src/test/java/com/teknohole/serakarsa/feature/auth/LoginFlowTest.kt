package com.teknohole.serakarsa.feature.auth

import com.teknohole.serakarsa.core.common.error.NetworkError
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.data.push.GlobalPushSync
import com.teknohole.serakarsa.core.datastore.AuthPreferences
import com.teknohole.serakarsa.core.network.model.BaseResponse
import com.teknohole.serakarsa.feature.auth.data.repository.AuthRepositoryImpl
import com.teknohole.serakarsa.feature.auth.data.source.remote.dto.LoginRequestDto
import com.teknohole.serakarsa.feature.auth.data.source.remote.dto.LoginResponseDto
import com.teknohole.serakarsa.feature.auth.data.source.remote.dto.LoginUserDto
import com.teknohole.serakarsa.feature.auth.data.source.remote.dto.RequestOtpRequestDto
import com.teknohole.serakarsa.feature.auth.data.source.remote.dto.VerifyRegisterRequestDto
import com.teknohole.serakarsa.feature.auth.data.source.remote.source.AuthRemoteDataSource
import com.teknohole.serakarsa.feature.auth.domain.model.LoginResult
import com.teknohole.serakarsa.feature.auth.domain.usecase.LoginUseCase
import com.teknohole.serakarsa.feature.auth.domain.usecase.ResendRegisterOtpUseCase
import com.teknohole.serakarsa.feature.auth.domain.usecase.VerifyRegisterOtpUseCase
import com.teknohole.serakarsa.feature.auth.domain.usecase.validation.ValidateEmailUseCase
import com.teknohole.serakarsa.feature.auth.domain.usecase.validation.ValidatePasswordUseCase
import com.teknohole.serakarsa.feature.auth.presentation.login.AuthViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.*

@OptIn(ExperimentalCoroutinesApi::class)
class LoginFlowTest {
    private val remote = mock<AuthRemoteDataSource>()
    private val preferences = mock<AuthPreferences>()
    private val push = mock<GlobalPushSync>()
    private val repository = AuthRepositoryImpl(remote, preferences)
    private val request = LoginRequestDto("Test@example.com", "test-password")
    private val resend = RequestOtpRequestDto("test@example.com", "REGISTRATION_NEW_USER")
    private val inactive = LoginResponseDto(null, null, LoginUserDto("id", resend.email, "inactive"))
    private val active = LoginResponseDto("access", "refresh", LoginUserDto(null, resend.email, "active"))

    private fun <T> response(status: Int, data: T) = Resource.Success(
        BaseResponse(true, status, "SUCCESS", null, null, "", null, data)
    )

    private fun login() = AuthViewModel(
        LoginUseCase(repository), ResendRegisterOtpUseCase(repository),
        ValidateEmailUseCase(), ValidatePasswordUseCase(), push
    ).apply {
        onEmailChanged(request.identifier)
        onPasswordChanged(request.password)
        onLoginClicked()
    }

    @Before
    fun setUp() = Dispatchers.setMain(StandardTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun inactiveLoginRequestsOtpOnceAndDoesNotStartSession() = runTest {
        whenever(remote.login(request)).thenReturn(response(202, inactive))
        whenever(remote.requestOtp(resend)).thenReturn(response(200, Unit))
        val model = login()
        model.onLoginClicked()
        advanceUntilIdle()
        verify(remote).login(request)
        verify(remote).requestOtp(resend)
        verifyNoInteractions(preferences, push)
        assertEquals(LoginResult.RequiresVerification(resend.email, "id"), model.uiState.value.loginResult)
        model.onNavigationHandled()
        assertNull(model.uiState.value.loginResult)
    }

    @Test
    fun activeLoginPersistsTokensAndSkipsOtp() = runTest {
        whenever(remote.login(request)).thenReturn(response(200, active))
        val model = login()
        advanceUntilIdle()
        verify(preferences).saveTokens("access", "refresh")
        verify(push).syncInBackground()
        verify(remote, never()).requestOtp(any())
        assertEquals(LoginResult.Authenticated, model.uiState.value.loginResult)
    }

    @Test
    fun failedOtpDeliveryKeepsLoginOpen() = runTest {
        whenever(remote.login(request)).thenReturn(response(202, inactive))
        whenever(remote.requestOtp(resend)).thenReturn(Resource.Error(NetworkError.ApiMessage("OTP gagal")))
        val model = login()
        advanceUntilIdle()
        assertNull(model.uiState.value.loginResult)
        assertNotNull(model.uiState.value.errorMessage)
        assertFalse(model.uiState.value.isLoading)
        verifyNoInteractions(preferences, push)
    }

    @Test
    fun missingTokensOrRegistrationIdCannotOpenHome() = runTest {
        whenever(remote.login(request)).thenReturn(
            response(200, active.copy(refreshToken = "")),
            response(202, inactive.copy(user = null))
        )
        repeat(2) {
            val model = login()
            advanceUntilIdle()
            assertNull(model.uiState.value.loginResult)
            assertNotNull(model.uiState.value.errorMessage)
        }
        verifyNoInteractions(preferences, push)
    }

    @Test
    fun registrationOnlyCreatesSessionAfterValidOtp() = runTest {
        val verifyRegistration = VerifyRegisterOtpUseCase(repository)
        val body = VerifyRegisterRequestDto("123456", "id")
        whenever(remote.verifyRegistration(body)).thenReturn(
            Resource.Error(NetworkError.ApiMessage("Invalid OTP")),
            response(200, active.copy(accessToken = null)),
            response(200, active)
        )
        repeat(2) {
            assertTrue(verifyRegistration("id", "123456") is Resource.Error)
            verifyNoInteractions(preferences)
        }
        assertTrue(verifyRegistration("id", "123456") is Resource.Success)
        verify(preferences).saveTokens("access", "refresh")
        verify(remote, never()).verifyOtp(any())
    }
}
