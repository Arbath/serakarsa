package com.teknohole.serakarsa.feature.auth.domain.usecase.validation

import com.teknohole.serakarsa.core.common.utils.UiText
import com.teknohole.serakarsa.core.domain.model.ValidationResult
import javax.inject.Inject

class ValidateTextUseCase @Inject constructor() {
    operator fun invoke(
        text: String,
        emptyError: UiText,
        maxLength: Int? = null,
        lengthError: UiText? = null
    ): ValidationResult {
        if (text.isBlank()) return ValidationResult(false, emptyError)
        if (maxLength != null && text.length > maxLength) return ValidationResult(
            false,
            lengthError
        )
        return ValidationResult(true)
    }
}