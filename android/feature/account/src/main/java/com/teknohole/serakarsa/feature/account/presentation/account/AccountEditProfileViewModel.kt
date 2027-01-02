package com.teknohole.serakarsa.feature.account.presentation.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.teknohole.serakarsa.core.common.domain.Gender
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.common.state.FormField
import com.teknohole.serakarsa.core.common.utils.UiText
import com.teknohole.serakarsa.core.domain.model.UpdateProfileRequest
import com.teknohole.serakarsa.core.domain.usecase.user.GetUserUseCase
import com.teknohole.serakarsa.core.domain.usecase.user.UpdateProfileUseCase
import com.teknohole.serakarsa.core.designsystem.utils.asUiText
import com.teknohole.serakarsa.feature.account.R
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.Date
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class AccountEditProfileViewModel @Inject constructor(
    private val getUserUseCase: GetUserUseCase,
    private val updateProfileUseCase: UpdateProfileUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AccountEditProfileUiState())
    val uiState: StateFlow<AccountEditProfileUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<AccountEditProfileUiEvent>()
    val uiEvent = _uiEvent.receiveAsFlow()

    private var hasPrefilledProfile = false

    init {
        observeUserProfile()
        fetchUserIfNotExist()
    }

    private fun observeUserProfile() = viewModelScope.launch {
        getUserUseCase.userState.collect { result ->
            when (result) {
                is Resource.Success -> if (!hasPrefilledProfile) {
                    hasPrefilledProfile = true
                    val user = result.data
                    _uiState.update {
                        it.copy(
                            firstName = FormField(user.firstName),
                            lastName = FormField(user.lastName),
                            email = FormField(user.email),
                            phoneNumber = FormField(user.phoneNumber),
                            address = FormField(user.address.orEmpty()),
                            birthday = FormField(user.birthday),
                            gender = user.gender,
                            profilePicture = user.profilePicture,
                            isLoadingProfile = false
                        )
                    }
                }

                is Resource.Error -> if (!hasPrefilledProfile) {
                    _uiState.update { it.copy(isLoadingProfile = false) }
                    _uiEvent.send(AccountEditProfileUiEvent.ShowMessage(result.error.asUiText()))
                }

                Resource.Loading -> Unit
                null -> Unit
            }
        }
    }

    private fun fetchUserIfNotExist() {
        if (getUserUseCase.userState.value !is Resource.Success) {
            viewModelScope.launch {
                getUserUseCase.refreshUser()
            }
        }
    }

    fun onFieldChanged(value: String, fieldType: AccountEditProfileFieldType) {
        _uiState.update { currentState ->
            when (fieldType) {
                AccountEditProfileFieldType.FIRST_NAME -> currentState.copy(
                    firstName = currentState.firstName.copy(
                        value = value,
                        error = validateRequired(value, R.string.account_error_first_name_empty),
                        isTouched = true
                    )
                )

                AccountEditProfileFieldType.LAST_NAME -> currentState.copy(
                    lastName = currentState.lastName.copy(
                        value = value,
                        error = validateRequired(value, R.string.account_error_last_name_empty),
                        isTouched = true
                    )
                )

                AccountEditProfileFieldType.EMAIL -> currentState.copy(
                    email = currentState.email.copy(
                        value = value,
                        error = validateEmail(value),
                        isTouched = true
                    )
                )

                AccountEditProfileFieldType.PHONE_NUMBER -> {
                    val filtered = value.filter { it.isDigit() || it == '+' || it == ' ' || it == '-' }
                    currentState.copy(
                        phoneNumber = currentState.phoneNumber.copy(
                            value = filtered,
                            error = validatePhoneNumber(filtered),
                            isTouched = true
                        )
                    )
                }

                AccountEditProfileFieldType.ADDRESS -> currentState.copy(
                    address = currentState.address.copy(
                        value = value,
                        isTouched = true
                    )
                )
            }
        }
    }

    fun onGenderChanged(gender: Gender) {
        _uiState.update { it.copy(gender = gender) }
    }

    fun onBirthdayChanged(birthday: Date) {
        _uiState.update {
            it.copy(birthday = it.birthday.copy(value = birthday, error = null, isTouched = true))
        }
    }

    fun onSaveClicked() {
        val state = _uiState.value
        val firstNameError = validateRequired(
            state.firstName.value, R.string.account_error_first_name_empty
        )
        val lastNameError = validateRequired(
            state.lastName.value, R.string.account_error_last_name_empty
        )
        val emailError = validateEmail(state.email.value)
        val phoneError = validatePhoneNumber(state.phoneNumber.value)
        val birthdayError = if (state.birthday.value == null) {
            UiText.StringResource(R.string.account_error_birthday_empty)
        } else {
            null
        }

        val hasError = listOf(
            firstNameError,
            lastNameError,
            emailError,
            phoneError,
            birthdayError
        ).any { it != null }

        _uiState.update {
            it.copy(
                firstName = it.firstName.copy(error = firstNameError, isTouched = true),
                lastName = it.lastName.copy(error = lastNameError, isTouched = true),
                email = it.email.copy(error = emailError, isTouched = true),
                phoneNumber = it.phoneNumber.copy(error = phoneError, isTouched = true),
                birthday = it.birthday.copy(error = birthdayError, isTouched = true)
            )
        }

        if (hasError) return

        saveProfile()
    }

    private fun saveProfile() = viewModelScope.launch {
        val state = _uiState.value
        _uiState.update { it.copy(isSaving = true) }

        val request = UpdateProfileRequest(
            firstName = state.firstName.value.trim(),
            lastName = state.lastName.value.trim(),
            gender = state.gender,
            birthday = state.birthday.value ?: Date(),
            email = state.email.value.trim(),
            phoneNumber = state.phoneNumber.value.trim(),
            address = state.address.value.trim().ifBlank { null }
        )

        when (val result = updateProfileUseCase(request)) {
            is Resource.Success -> {
                _uiState.update { it.copy(isSaving = false) }
                _uiEvent.send(AccountEditProfileUiEvent.Saved)
            }

            is Resource.Error -> {
                _uiState.update { it.copy(isSaving = false) }
                _uiEvent.send(AccountEditProfileUiEvent.ShowMessage(result.error.asUiText()))
            }

            Resource.Loading -> Unit
        }
    }

    private fun validateRequired(value: String, errorResId: Int): UiText? {
        return if (value.isBlank()) UiText.StringResource(errorResId) else null
    }

    private fun validateEmail(value: String): UiText? {
        return when {
            value.isBlank() -> UiText.StringResource(R.string.account_error_email_empty)
            !EMAIL_REGEX.matches(value.trim()) -> UiText.StringResource(R.string.account_error_email_invalid)
            else -> null
        }
    }

    private fun validatePhoneNumber(value: String): UiText? {
        val digits = value.filter { it.isDigit() }
        return when {
            value.isBlank() -> UiText.StringResource(R.string.account_error_phone_empty)
            digits.length !in 8..15 -> UiText.StringResource(R.string.account_error_phone_invalid)
            else -> null
        }
    }

    private companion object {
        val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    }
}
