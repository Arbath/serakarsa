package com.teknohole.feature.auth.presentation.register

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.teknohole.core.common.result.Resource
import com.teknohole.core.data.push.GlobalPushSync
import com.teknohole.core.navigation.RegisterOtpRoute
import com.teknohole.designsystem.utils.asUiText
import com.teknohole.feature.auth.domain.usecase.ResendRegisterOtpUseCase
import com.teknohole.feature.auth.domain.usecase.VerifyRegisterOtpUseCase
import com.teknohole.feature.auth.domain.usecase.validation.ValidateEmailUseCase
import com.teknohole.feature.auth.domain.usecase.validation.ValidateOtpUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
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
    private val registrationId = savedStateHandle.toRoute<RegisterOtpRoute>().registrationId


    private val _uiState = MutableStateFlow(RegisterOtpUiState())
    val uiState: StateFlow<RegisterOtpUiState> = _uiState.asStateFlow()

    init {
        startTimer()
    }

    fun startTimer() = viewModelScope.launch {
        _uiState.update { it.copy(resendTimer = 60) }
        for (i in 60 downTo 0) {
            _uiState.update { it.copy(resendTimer = i) }
            delay(1.seconds)
        }
        _uiState.update { it.copy(canResend = true) }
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
            otp = currentState.otp.value,
            email = currentState.email
        )

        when (result) {
            is Resource.Success -> {
                _uiState.update { it.copy(isLoading = false, isSuccess = true) }
                // Registrasi berakhir dengan sesi login: sinkronkan push tanpa menunggu UI.
                globalPushSync.syncInBackground()
            }

            is Resource.Error -> _uiState.update {
                it.copy(
                    isLoading = false,
                    isSuccess = false,
                    errorMessage = result.error.asUiText()
                )
            }

            else -> {}
        }
    }

    fun onResendOtpClicked() = viewModelScope.launch {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        val currentState = _uiState.value

        val result = resendRegisterOtpUseCase(
            email = currentState.email
        )

        when (result) {
            is Resource.Error -> _uiState.update {
                it.copy(
                    isLoading = false,
                    isSuccess = false,
                    errorMessage = result.error.asUiText()
                )
            }

            is Resource.Success -> {
                _uiState.update { it.copy(isLoading = false, isSuccess = true, canResend = false) }
                startTimer()
            }

            else -> {}
        }
    }

    fun onSnackBarShown() {
        _uiState.update { it.copy(errorMessage = null, isSuccess = false) }
    }
}