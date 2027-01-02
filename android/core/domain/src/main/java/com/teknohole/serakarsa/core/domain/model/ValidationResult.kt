package com.teknohole.serakarsa.core.domain.model

import com.teknohole.serakarsa.core.common.utils.UiText

data class ValidationResult(
    val successful: Boolean,
    val errorMessage: UiText? = null
)
