package com.teknohole.serakarsa.feature.auth.presentation.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.data.push.GlobalPushSync
import com.teknohole.serakarsa.core.designsystem.utils.asUiText
import com.teknohole.serakarsa.feature.auth.domain.model.LoginResult
import com.teknohole.serakarsa.feature.auth.domain.usecase.LoginUseCase
import com.teknohole.serakarsa.feature.auth.domain.usecase.ResendRegisterOtpUseCase
import com.teknohole.serakarsa.feature.auth.domain.usecase.validation.ValidateEmailUseCase
import com.teknohole.serakarsa.feature.auth.domain.usecase.validation.ValidatePasswordUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel //for hilt automatically inject LoginUseCase
class AuthViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val resendRegisterOtpUseCase: ResendRegisterOtpUseCase,
    private val validateEmailUseCase: ValidateEmailUseCase,
    private val validatePasswordUseCase: ValidatePasswordUseCase,
    private val globalPushSync: GlobalPushSync
) : ViewModel() {
    private val _uiState = MutableStateFlow<LoginUiState>(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChanged(value: String) {
        val result = validateEmailUseCase(
            email = value
        )
        _uiState.update {
            it.copy(email = it.email.copy(value = value, error = result.errorMessage))
        }
    }

    fun onPasswordChanged(value: String) {
        val result = validatePasswordUseCase(
            password = value
        )
        _uiState.update {
            it.copy(password = it.password.copy(value = value, error = result.errorMessage))
        }
    }

    fun onLoginClicked() {
        val currentState = _uiState.value
        if (currentState.isLoading || currentState.loginResult != null) return

        val emailResult = validateEmailUseCase(
            email = currentState.email.value
        )
        val passwordResult = validatePasswordUseCase(
            password = currentState.password.value
        )

        val hasError = listOf<Boolean>(
            !emailResult.successful,
            !passwordResult.successful
        ).any { it }

        if (hasError) {
            _uiState.update {
                it.copy(
                    email = it.email.copy(error = emailResult.errorMessage),
                    password = it.password.copy(error = passwordResult.errorMessage)
                )
            }
            return
        }
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            val result = loginUseCase(currentState.email.value, currentState.password.value)
            when (result) {
                is Resource.Success -> when (val login = result.data) {
                    LoginResult.Authenticated -> {
                        _uiState.update { it.copy(isLoading = false, loginResult = login) }
                        globalPushSync.syncInBackground()
                    }
                    is LoginResult.RequiresVerification -> {
                        when (val otp = resendRegisterOtpUseCase(login.email)) {
                            is Resource.Success -> _uiState.update {
                                it.copy(isLoading = false, loginResult = login)
                            }
                            is Resource.Error -> _uiState.update {
                                it.copy(isLoading = false, errorMessage = otp.error.asUiText())
                            }
                            Resource.Loading -> Unit
                        }
                    }
                }
                is Resource.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.error.asUiText())
                }
                Resource.Loading -> Unit
            }
        }
    }

    fun onNavigationHandled() {
        _uiState.update { it.copy(loginResult = null) }
    }

    fun onSnackBarShown() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
