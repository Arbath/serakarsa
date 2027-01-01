package com.teknohole.serakarsa.core.common.result

import com.teknohole.serakarsa.core.common.utils.UiText

sealed interface UiResource<out T> {
    data class Loading<T>(
        val previousData: T? = null
    ) : UiResource<T>

    data class Success<T>(
        val data: T
    ) : UiResource<T>

    data class Error<T>(
        val message: UiText,
        val previousData: T? = null
    ) : UiResource<T>
}