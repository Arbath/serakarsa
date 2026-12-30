package com.teknohole.feature.auth.domain.usecase.validation

import com.teknohole.core.common.utils.UiText
import com.teknohole.core.domain.model.ValidationResult
import com.teknohole.feature.auth.R
import javax.inject.Inject

class ValidateEmailUseCase @Inject constructor() {
    operator fun invoke(email: String): ValidationResult {
        if (email.isBlank()) ValidationResult(
            false,
            UiText.StringResource(R.string.auth_error_email_empty)
        )
        if (!email.contains("@")) ValidationResult(
            false,
            UiText.StringResource(R.string.auth_error_email_not_valid)
        )
        return ValidationResult(true)
    }
}