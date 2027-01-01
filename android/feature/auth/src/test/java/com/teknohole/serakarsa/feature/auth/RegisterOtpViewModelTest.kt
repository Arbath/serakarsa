package com.teknohole.serakarsa.feature.auth

import androidx.lifecycle.SavedStateHandle
import com.teknohole.serakarsa.core.data.push.GlobalPushSync
import com.teknohole.serakarsa.feature.auth.domain.usecase.ResendRegisterOtpUseCase
import com.teknohole.serakarsa.feature.auth.domain.usecase.VerifyRegisterOtpUseCase
import com.teknohole.serakarsa.feature.auth.domain.usecase.validation.ValidateEmailUseCase
import com.teknohole.serakarsa.feature.auth.domain.usecase.validation.ValidateOtpUseCase
import com.teknohole.serakarsa.feature.auth.presentation.register.RegisterOtpViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.mock
import org.robolectric.RobolectricTestRunner

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class RegisterOtpViewModelTest {
    private val testDispatcher = StandardTestDispatcher()
    private lateinit var viewModel: RegisterOtpViewModel
    private lateinit var mockVerifyRegisterOtpUseCase: VerifyRegisterOtpUseCase
    private lateinit var mockResendRegisterOtpUseCase: ResendRegisterOtpUseCase
    private lateinit var mockValidateOtpUseCase: ValidateOtpUseCase
    private lateinit var mockValidateEmailUseCase: ValidateEmailUseCase
    private lateinit var globalPushSync: GlobalPushSync

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        mockVerifyRegisterOtpUseCase = mock()
        mockResendRegisterOtpUseCase = mock()
        mockValidateOtpUseCase = mock()
        mockValidateEmailUseCase = mock()
        globalPushSync = mock()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `resend button appears after 60 seconds timer finishes`() = runTest {
        val savedStateHandle =
            SavedStateHandle(mapOf("registrationId" to "testing", "email" to "admin@teknohole.com"))

        viewModel = RegisterOtpViewModel(
            mockVerifyRegisterOtpUseCase,
            mockResendRegisterOtpUseCase,
            mockValidateOtpUseCase,
            mockValidateEmailUseCase,
            globalPushSync,
            savedStateHandle
        )

        Assert.assertFalse(
            "Tombol resend tidak boleh muncul di awal",
            viewModel.uiState.value.canResend
        )
        Assert.assertEquals(60, viewModel.uiState.value.resendTimer)

        advanceUntilIdle()

        Assert.assertEquals(0, viewModel.uiState.value.resendTimer)
        Assert.assertTrue(
            "Tombol resend harus muncul setelah 60 detik",
            viewModel.uiState.value.canResend
        )
    }
}