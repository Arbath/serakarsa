package com.teknohole.serakarsa.feature.account.presentation.account

import com.teknohole.serakarsa.core.common.domain.Gender
import com.teknohole.serakarsa.core.common.state.FormField
import java.util.Date

enum class AccountEditProfileFieldType {
    FIRST_NAME, LAST_NAME, EMAIL, PHONE_NUMBER, ADDRESS
}

data class AccountEditProfileUiState(
    val firstName: FormField<String> = FormField(""),
    val lastName: FormField<String> = FormField(""),
    val email: FormField<String> = FormField(""),
    val phoneNumber: FormField<String> = FormField(""),
    val address: FormField<String> = FormField(""),
    val birthday: FormField<Date?> = FormField(null),
    val gender: Gender = Gender.MALE,

    val profilePicture: String? = null,
    val isLoadingProfile: Boolean = true,
    val isSaving: Boolean = false,
)
