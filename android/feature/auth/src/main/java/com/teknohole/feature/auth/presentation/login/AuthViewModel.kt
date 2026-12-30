package com.teknohole.feature.auth.presentation.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.teknohole.core.common.result.Resource
import com.teknohole.core.data.push.GlobalPushSync
import com.teknohole.designsystem.utils.asUiText
import com.teknohole.feature.auth.domain.usecase.LoginUseCase
import com.teknohole.feature.auth.domain.usecase.validation.ValidateEmailUseCase
import com.teknohole.feature.auth.domain.usecase.validation.ValidatePasswordUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel //for hilt automatically inject LoginUseCase
class AuthViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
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
        login()
    }

    private fun login() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val currentState = _uiState.value
            when (val result =
                loginUseCase(currentState.email.value, currentState.password.value)) {
                is Resource.Error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.error.asUiText(),
                        )

                    }

                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isSuccess = true,
                            errorMessage = null,
                        )
                    }
                    // Fire-and-forget: push tidak boleh memblokir navigasi.
                    globalPushSync.syncInBackground()
                }

                else -> Unit
            }
        }
    }

    fun onSnackBarShown() {
        _uiState.update { it.copy(errorMessage = null, isSuccess = false) }
    }
}