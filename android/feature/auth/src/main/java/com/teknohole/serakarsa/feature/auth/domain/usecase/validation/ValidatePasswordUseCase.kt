package com.teknohole.serakarsa.feature.auth.domain.usecase.validation

import com.teknohole.serakarsa.core.common.utils.UiText
import com.teknohole.serakarsa.core.domain.model.ValidationResult
import com.teknohole.serakarsa.feature.auth.R
import javax.inject.Inject

class ValidatePasswordUseCase @Inject constructor() {
    operator fun invoke(password: String): ValidationResult {
        if (password.isBlank()) ValidationResult(
            false,
            UiText.StringResource(R.string.auth_error_password_empty)
        )
        if (password.length < 8) ValidationResult(
            false,
            UiText.StringResource(R.string.auth_error_password_less_than, 8)
        )
        return ValidationResult(true)
    }
}