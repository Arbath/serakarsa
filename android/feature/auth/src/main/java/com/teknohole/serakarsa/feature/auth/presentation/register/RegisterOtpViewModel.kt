package com.teknohole.serakarsa.feature.auth.presentation.register

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.common.state.FormField
import com.teknohole.serakarsa.core.data.push.GlobalPushSync
import com.teknohole.serakarsa.core.navigation.RegisterOtpRoute
import com.teknohole.serakarsa.core.designsystem.utils.asUiText
import com.teknohole.serakarsa.feature.auth.domain.usecase.ResendRegisterOtpUseCase
import com.teknohole.serakarsa.feature.auth.domain.usecase.VerifyRegisterOtpUseCase
import com.teknohole.serakarsa.feature.auth.domain.usecase.validation.ValidateEmailUseCase
import com.teknohole.serakarsa.feature.auth.domain.usecase.validation.ValidateOtpUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds

@HiltViewModel
class RegisterOtpViewModel @Inject constructor(
    private val verifyRegisterOtpUseCase: VerifyRegisterOtpUseCase,
    private val resendRegisterOtpUseCase: ResendRegisterOtpUseCase,
    private val validateOtpUseCase: ValidateOtpUseCase,
    private val validateEmailUseCase: ValidateEmailUseCase,
    private val globalPushSync: GlobalPushSync,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val args = savedStateHandle.toRoute<RegisterOtpRoute>()

    private val registrationId = args.registrationId

    private val _uiState = MutableStateFlow(RegisterOtpUiState(
        email = args.email
    ))
    val uiState: StateFlow<RegisterOtpUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    init {
        startTimer()
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            for (remaining in 60 downTo 1) {
                _uiState.update { it.copy(canResend = false, resendTimer = remaining) }
                delay(1.seconds)
            }
            _uiState.update { it.copy(resendTimer = 0, canResend = true) }
        }
    }

    fun onOtpChanged(value: String) {
        val filteredValue = value.filter { it.isDigit() }.take(6)

        _uiState.update { currentState ->
            val result = validateOtpUseCase(
                otp = filteredValue,
            )
            currentState.copy(
                otp = currentState.otp.copy(value = filteredValue, error = result.errorMessage),
            )
        }
    }

    fun onSubmitOtp() {
        val currentState = _uiState.value

        if (currentState.isLoading || currentState.isResending) return

        val otpResult = validateOtpUseCase(
            otp = currentState.otp.value
        )

        val emailResult = validateEmailUseCase(
            email = currentState.email
        )

        val hasError = listOf<Boolean>(
            !otpResult.successful,
            !emailResult.successful
        ).any { it }

        if (hasError) {
            _uiState.update {
                it.copy(
                    otp = it.otp.copy(error = otpResult.errorMessage),
                    errorMessage = emailResult.errorMessage
                )
            }
            return
        }

        verifyOtp()
    }

    private fun verifyOtp() = viewModelScope.launch {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        val currentState = _uiState.value

        val result = verifyRegisterOtpUseCase(
            registrationId = registrationId,
            otp = currentState.otp.value
        )

        when (result) {
            is Resource.Success -> {
                _uiState.update { it.copy(isLoading = false, isVerifySuccess = true) }
                // Registrasi berakhir dengan sesi login: sinkronkan push tanpa menunggu UI.
                globalPushSync.syncInBackground()
            }

            is Resource.Error -> _uiState.update {
                it.copy(
                    isLoading = false,
                    isVerifySuccess = false,
                    errorMessage = result.error.asUiText()
                )
            }

            else -> {}
        }
    }

    fun onResendOtpClicked() = viewModelScope.launch {
        val currentState = _uiState.value

        if (
            !currentState.canResend || currentState.isLoading || currentState.isResending
        ) return@launch

        _uiState.update {
            it.copy(
                isResending = true,
                errorMessage = null,
                isResendSuccess = false
            )
        }

        val result = resendRegisterOtpUseCase(
            email = currentState.email
        )

        when (result) {
            is Resource.Error -> _uiState.update {
                it.copy(
                    isResending = false,
                    isResendSuccess = false,
                    errorMessage = result.error.asUiText()
                )
            }

            is Resource.Success -> {
                _uiState.update { it.copy(isResending = false, isResendSuccess = true, canResend = false, otp = FormField("")) }
                startTimer()
            }

            Resource.Loading -> Unit
        }
    }

    fun onSnackBarShown() {
        _uiState.update { it.copy(errorMessage = null, isResendSuccess = false) }
    }

    fun onVerificationHandled() {
        _uiState.update {
            it.copy(isVerifySuccess = false)
        }
    }
}