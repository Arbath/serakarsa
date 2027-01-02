package com.teknohole.serakarsa.feature.iot.domain.usecase.validation

import com.teknohole.serakarsa.core.common.utils.UiText
import com.teknohole.serakarsa.core.domain.model.ValidationResult
import javax.inject.Inject

class ValidateScheduleDurationUseCase @Inject constructor() {
    operator fun invoke(duration: String): ValidationResult {
        if (duration.isBlank()) {
            return ValidationResult(
                successful = false,
                errorMessage = UiText.DynamicString("Durasi jadwal tidak boleh kosong")
            )
        }
        if (!duration.all { it.isDigit() }) {
            return ValidationResult(
                successful = false,
                errorMessage = UiText.DynamicString("Durasi jadwal harus berupa angka")
            )
        }
        return ValidationResult(
            successful = true
        )
    }
}