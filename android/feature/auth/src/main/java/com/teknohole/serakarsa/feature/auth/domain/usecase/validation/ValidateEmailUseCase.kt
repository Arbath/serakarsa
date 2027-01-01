package com.teknohole.serakarsa.feature.auth.domain.usecase.validation

import com.teknohole.serakarsa.core.common.utils.UiText
import com.teknohole.serakarsa.core.domain.model.ValidationResult
import com.teknohole.serakarsa.feature.auth.R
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