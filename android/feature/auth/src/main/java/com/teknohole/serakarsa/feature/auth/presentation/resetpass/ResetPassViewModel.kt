package com.teknohole.serakarsa.feature.auth.presentation.resetpass

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.common.utils.UiText
import com.teknohole.serakarsa.core.designsystem.utils.asUiText
import com.teknohole.serakarsa.feature.auth.R
import com.teknohole.serakarsa.feature.auth.domain.model.ResetPassTextFieldType
import com.teknohole.serakarsa.feature.auth.domain.model.ResetPasswordParam
import com.teknohole.serakarsa.feature.auth.domain.usecase.RequestResetPassOtpUseCase
import com.teknohole.serakarsa.feature.auth.domain.usecase.ResetPasswordUseCase
import com.teknohole.serakarsa.feature.auth.domain.usecase.VerifyResetPassOtpUseCase
import com.teknohole.serakarsa.feature.auth.domain.usecase.validation.ValidateEmailUseCase
import com.teknohole.serakarsa.feature.auth.domain.usecase.validation.ValidateOtpUseCase
import com.teknohole.serakarsa.feature.auth.domain.usecase.validation.ValidatePasswordUseCase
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
class ResetPassViewModel @Inject constructor(
    private val requestResetPassOtpUseCase: RequestResetPassOtpUseCase,
    private val verifyResetPassOtpUseCase: VerifyResetPassOtpUseCase,
    private val resetPasswordUseCase: ResetPasswordUseCase,
    private val validateEmailUseCase: ValidateEmailUseCase,
    private val validateOtpUseCase: ValidateOtpUseCase,
    private val validatePasswordUseCase: ValidatePasswordUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(ResetPassUiState())
    val uiState: StateFlow<ResetPassUiState> = _uiState.asStateFlow()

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

    fun prefillEmail(email: String?) {
        if (email.isNullOrBlank()) return
        _uiState.update { currentState ->
            if (currentState.email.value.isBlank()) {
                currentState.copy(email = currentState.email.copy(value = email))
            } else {
                currentState
            }
        }
    }

    fun onTextFieldChanged(value: String, textFieldType: ResetPassTextFieldType) {
        _uiState.update {
            when (textFieldType) {
                ResetPassTextFieldType.EMAIL -> {
                    val result = validateEmailUseCase(
                        email = value
                    )
                    it.copy(
                        email = it.email.copy(value = value, error = result.errorMessage)
                    )
                }

                ResetPassTextFieldType.OTP -> {
                    val filteredValue = value.filter { char -> char.isDigit() }.take(6)
                    val result = validateOtpUseCase(
                        otp = filteredValue
                    )
                    it.copy(
                        otp = it.otp.copy(value = filteredValue, error = result.errorMessage)
                    )
                }

                ResetPassTextFieldType.PASSWORD -> {
                    val result = validatePasswordUseCase(
                        password = value
                    )
                    it.copy(
                        password = it.password.copy(value = value, error = result.errorMessage)
                    )
                }

                ResetPassTextFieldType.VERIFY_PASSWORD -> {
                    val error = when {
                        value.isBlank() -> UiText.StringResource(R.string.auth_error_password_empty)
                        value != it.password.value -> UiText.StringResource(R.string.auth_error_password_not_same)
                        else -> null
                    }
                    it.copy(
                        verifyPassword = it.verifyPassword.copy(value = value, error = error)
                    )
                }
            }
        }
    }

    private fun requestResetPassOtp() = viewModelScope.launch {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        val currentState = _uiState.value

        when (val result = requestResetPassOtpUseCase(currentState.email.value)) {
            is Resource.Success -> _uiState.update {
                it.copy(
                    isLoading = false,
                    isSuccess = true,
                    errorMessage = null,
                )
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

    private fun verifyOtp() = viewModelScope.launch {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        val currentState = _uiState.value

        val result = verifyResetPassOtpUseCase(
            email = currentState.email.value,
            otp = currentState.otp.value
        )

        when (result) {
            is Resource.Success<*> -> _uiState.update {
                it.copy(
                    isSuccess = true, errorMessage = null, isLoading = false
                )
            }

            is Resource.Error<*> -> _uiState.update {
                it.copy(
                    isLoading = false,
                    isSuccess = false,
                    errorMessage = result.error.asUiText()
                )
            }

            else -> {}
        }
    }

    private fun resetPassword() = viewModelScope.launch {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        val currentState = _uiState.value

        val param = ResetPasswordParam(
            email = currentState.email.value,
            newPassword = currentState.password.value,
            verifyPassword = currentState.verifyPassword.value,
            otp = currentState.otp.value
        )
        val result = resetPasswordUseCase(
            param = param
        )

        when (result) {
            is Resource.Success<*> -> _uiState.update {
                it.copy(
                    isLoading = false,
                    isSuccess = true,
                    errorMessage = null
                )
            }

            is Resource.Error<*> -> _uiState.update {
                it.copy(
                    isLoading = false,
                    isSuccess = false,
                    errorMessage = result.error.asUiText()
                )
            }

            else -> {}
        }
    }

    fun onRequestResetPassOtp() {
        val currentState = _uiState.value

        val emailResult = validateEmailUseCase(
            email = currentState.email.value
        )

        val hasError = !emailResult.successful

        if (hasError) {
            _uiState.update {
                it.copy(
                    email = it.email.copy(error = emailResult.errorMessage)
                )
            }
            return
        }

        requestResetPassOtp()
    }


    fun onVerifyOtp() {
        val currentState = _uiState.value

        val otpResult = validateOtpUseCase(
            otp = currentState.otp.value
        )

        if (!otpResult.successful) {


            _uiState.update {
                it.copy(
                    otp = it.otp.copy(error = otpResult.errorMessage)
                )
            }
            return
        }

        verifyOtp()
    }

    fun onResetPassword() {
        val currentState = _uiState.value

        val passwordResult = validatePasswordUseCase(
            password = currentState.password.value
        )
        val verifyPasswordError = when {
            currentState.verifyPassword.value.isBlank() -> UiText.StringResource(R.string.auth_error_password_empty)
            currentState.verifyPassword.value != currentState.password.value -> UiText.StringResource(
                R.string.auth_error_password_not_same
            )

            else -> null

        }

        val hasError = listOf<Boolean>(
            !passwordResult.successful,
            verifyPasswordError != null
        ).any { it }
        if (hasError) {

            _uiState.update {
                it.copy(
                    password = it.password.copy(error = passwordResult.errorMessage),
                    verifyPassword = it.verifyPassword.copy(error = verifyPasswordError)
                )
            }
            return
        }
        resetPassword()
    }

    fun onSnackBarShown() {
        _uiState.update { it.copy(errorMessage = null, isSuccess = false) }
    }
}

