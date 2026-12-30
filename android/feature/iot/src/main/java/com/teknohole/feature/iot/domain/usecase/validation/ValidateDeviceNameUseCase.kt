package com.teknohole.feature.iot.domain.usecase.validation

import com.teknohole.core.common.utils.UiText
import com.teknohole.core.domain.model.ValidationResult
import javax.inject.Inject

class ValidateDeviceNameUseCase @Inject constructor() {
    operator fun invoke(name: String): ValidationResult {
        if (name.isBlank()) {
            return ValidationResult(
                successful = false,
                errorMessage = UiText.DynamicString("Nama perangkat tidak boleh kosong")
            )
        }
        if (name.length > 50) {
            return ValidationResult(
                successful = false,
                errorMessage = UiText.DynamicString("Nama perangkat tidak boleh lebih dari 50 karakter")
            )
        }
        if (name.length < 3) {
            return ValidationResult(
                successful = false,
                errorMessage = UiText.DynamicString("Nama perangkat harus lebih dari 3 karakter")
            )
        }
        
        return ValidationResult(
            successful = true
        )
    }
}