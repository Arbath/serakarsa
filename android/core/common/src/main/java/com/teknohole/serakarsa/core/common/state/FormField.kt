package com.teknohole.serakarsa.core.common.state

import com.teknohole.serakarsa.core.common.utils.UiText

data class FormField<T>(
    val value: T,
    val error: UiText? = null,
    val isTouched: Boolean = false
) {
    val isError: Boolean get() = error != null
    val shouldShowError: Boolean
        get() = isTouched && isError
}
