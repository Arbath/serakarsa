package com.teknohole.feature.iot.domain.usecase.validation

import com.teknohole.core.common.utils.UiText
import com.teknohole.core.domain.model.ValidationResult
import com.teknohole.feature.iot.R
import javax.inject.Inject

class ValidateSensorNameUseCase @Inject constructor() {
    operator fun invoke(name: String): ValidationResult {
        if (name.isBlank()) {
            return ValidationResult(
                successful = false,
                errorMessage = UiText.StringResource(R.string.iot_error_form_sensor_name_empty)
            )
        }
        if (name.length > 50) {
            return ValidationResult(
                successful = false,
                errorMessage = UiText.StringResource(R.string.iot_error_form_sensor_name_too_long)
            )
        }
        if (name.length < 3) {
            return ValidationResult(
                successful = false,
                errorMessage = UiText.StringResource(R.string.iot_error_form_sensor_name_too_short)
            )
        }
        return ValidationResult(
            successful = true
        )
    }
}