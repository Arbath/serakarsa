package com.teknohole.serakarsa.feature.auth.presentation.register

import com.teknohole.serakarsa.core.common.domain.Gender
import com.teknohole.serakarsa.core.common.state.FormField
import com.teknohole.serakarsa.core.common.utils.UiText
import java.util.Date

data class RegisterUiState(
    val firstName: FormField<String> = FormField(""),

    val lastName: FormField<String> = FormField(""),

    val gender: Gender? = null,
    val genderError: UiText? = null,

    val email: FormField<String> = FormField(""),

    val password: FormField<String> = FormField(""),

    val verifyPassword: FormField<String> = FormField(""),

    val address: FormField<String> = FormField(""),

    val birthday: Date? = null,
    val birthdayError: UiText? = null,

    val registrationId: String? = null,

    val isLoading: Boolean = false,
    val errorMessage: UiText? = null,
    val isSuccess: Boolean = false
)