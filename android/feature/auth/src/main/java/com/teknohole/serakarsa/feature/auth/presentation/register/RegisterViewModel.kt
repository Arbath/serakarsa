package com.teknohole.serakarsa.feature.auth.presentation.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.teknohole.serakarsa.core.common.domain.Gender
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.common.utils.UiText
import com.teknohole.serakarsa.core.designsystem.utils.asUiText
import com.teknohole.serakarsa.feature.auth.R
import com.teknohole.serakarsa.feature.auth.domain.model.RegisterParam
import com.teknohole.serakarsa.feature.auth.domain.model.RegisterTextFieldType
import com.teknohole.serakarsa.feature.auth.domain.usecase.RegisterUseCase
import com.teknohole.serakarsa.feature.auth.domain.usecase.validation.ValidateEmailUseCase
import com.teknohole.serakarsa.feature.auth.domain.usecase.validation.ValidatePasswordUseCase
import com.teknohole.serakarsa.feature.auth.domain.usecase.validation.ValidateTextUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Date
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val registerUseCase: RegisterUseCase,
    private val validateEmailUseCase: ValidateEmailUseCase,
    private val validatePasswordUseCase: ValidatePasswordUseCase,
    private val validateTextUseCase: ValidateTextUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow<RegisterUiState>(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onTextFieldChanged(
        value: String,
        textFieldType: RegisterTextFieldType
    ) {
        _uiState.update { state ->
            when (textFieldType) {
                RegisterTextFieldType.FIRST_NAME -> {
                    val result = validateTextUseCase(
                        value, UiText.StringResource(R.string.auth_error_first_name_empty), 20,
                        UiText.StringResource(R.string.auth_error_first_name_more_than, 20)
                    )
                    state.copy(
                        firstName = state.firstName.copy(
                            value = value,
                            error = result.errorMessage
                        ),
                    )
                }

                RegisterTextFieldType.LAST_NAME -> {
                    val result = validateTextUseCase(
                        text = state.lastName.value,
                        emptyError = UiText.StringResource(R.string.auth_error_last_name_empty),
                        maxLength = 50,
                        lengthError = UiText.StringResource(
                            R.string.auth_error_last_name_more_than,
                            50
                        )
                    )
                    state.copy(
                        lastName = state.lastName.copy(value = value, error = result.errorMessage),
                    )
                }


                RegisterTextFieldType.EMAIL -> {
                    val result = validateEmailUseCase(
                        email = value
                    )
                    state.copy(
                        email = state.email.copy(value = value, error = result.errorMessage),
                    )
                }

                RegisterTextFieldType.PASSWORD -> {
                    val result = validatePasswordUseCase(
                        password = value
                    )
                    state.copy(
                        password = state.password.copy(value = value, error = result.errorMessage),
                    )
                }

                RegisterTextFieldType.VERIFY_PASSWORD -> {
                    val error =
                        if (value != state.password.value) UiText.StringResource(R.string.auth_error_password_not_same) else null
                    state.copy(
                        verifyPassword = state.verifyPassword.copy(
                            value = value,
                            error = error
                        ),
                    )
                }

                RegisterTextFieldType.ADDRESS ->
                    state.copy(
                        address = state.address.copy(value = value, error = null),
                    )
            }
        }
    }

    fun onGenderChanged(value: Gender) {
        _uiState.update { it.copy(gender = value, errorMessage = null) }
    }

    fun onBirthdayChanged(value: Date) {
        _uiState.update { it.copy(birthday = value, errorMessage = null) }
    }

    fun onRegisterClicked() {
        val state = _uiState.value

        val firstNameResult = validateTextUseCase(
            text = state.firstName.value,
            emptyError = UiText.StringResource(R.string.auth_error_first_name_empty),
            maxLength = 20,
            lengthError = UiText.StringResource(R.string.auth_error_first_name_more_than, 20),
        )
        val lastNameResult = validateTextUseCase(
            text = state.lastName.value,
            emptyError = UiText.StringResource(R.string.auth_error_last_name_empty),
            maxLength = 50,
            lengthError = UiText.StringResource(R.string.auth_error_last_name_more_than, 50),
        )
        val emailResult = validateEmailUseCase(
            email = state.email.value
        )
        val passwordResult = validatePasswordUseCase(state.password.value)
        val verifyPasswordError = when {
            state.verifyPassword.value.isBlank() -> UiText.StringResource(R.string.auth_error_password_empty)
            state.verifyPassword.value != state.password.value -> UiText.StringResource(R.string.auth_error_password_not_same)
            else -> null
        }

        val genderError =
            if (state.gender == null) UiText.StringResource(R.string.auth_error_gender_empty) else null
        val birthdayError =
            if (state.birthday == null) UiText.StringResource(R.string.auth_error_birthday_empty) else null

        val hasError = listOf(
            !firstNameResult.successful,
            !lastNameResult.successful,
            !emailResult.successful,
            !passwordResult.successful,
            verifyPasswordError != null,
            genderError != null,
            birthdayError != null
        ).any { it }


        if (hasError) {
            _uiState.update {
                it.copy(
                    firstName = it.firstName.copy(error = firstNameResult.errorMessage),
                    lastName = it.lastName.copy(error = lastNameResult.errorMessage),
                    email = it.email.copy(error = emailResult.errorMessage),
                    password = it.password.copy(error = passwordResult.errorMessage),
                    verifyPassword = it.verifyPassword.copy(error = verifyPasswordError),
                    genderError = genderError,
                    birthdayError = birthdayError,
                )
            }
            return
        }
        register()
    }

    private fun register() = viewModelScope.launch {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        val currentState = _uiState.value

        val param = RegisterParam(
            firstName = currentState.firstName.value,
            lastName = currentState.lastName.value,
            gender = currentState.gender ?: Gender.MALE,
            birthday = currentState.birthday!!.toInstant().toString(),
            email = currentState.email.value,
            password = currentState.password.value,
            verifyPassword = currentState.verifyPassword.value,
            address = currentState.address.value
        )
        when (val result = registerUseCase(param)) {
            is Resource.Success -> _uiState.update {
                it.copy(
                    registrationId = result.data,
                    isSuccess = true,
                    isLoading = false
                )
            }

            is Resource.Error -> _uiState.update {
                it.copy(
                    errorMessage = result.error.asUiText(),
                    isLoading = false
                )
            }

            else -> {}
        }
    }

    fun onSnackBarShown() {
        _uiState.update { it.copy(errorMessage = null, isSuccess = false) }
    }
}

