package com.teknohole.feature.auth.domain.usecase.validation

import com.teknohole.core.common.utils.UiText
import com.teknohole.core.domain.model.ValidationResult
import com.teknohole.feature.auth.R
import javax.inject.Inject

class ValidateOtpUseCase @Inject constructor() {
    operator fun invoke(otp: String): ValidationResult {

        if (otp.isBlank()) return ValidationResult(
            false,
            UiText.StringResource(R.string.auth_error_otp_empty)
        )
        if (otp.length != 6) return ValidationResult(
            false,
            UiText.StringResource(R.string.auth_error_otp_length, 6)
        )
        if (!otp.all { it.isDigit() }) return ValidationResult(
            false,
            UiText.StringResource(R.string.auth_error_otp_not_number)
        )

        return ValidationResult(true)
    }
}