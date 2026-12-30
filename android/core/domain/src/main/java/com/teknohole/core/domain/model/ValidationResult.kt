package com.teknohole.core.domain.model

import com.teknohole.core.common.utils.UiText

data class ValidationResult(
    val successful: Boolean,
    val errorMessage: UiText? = null
)
