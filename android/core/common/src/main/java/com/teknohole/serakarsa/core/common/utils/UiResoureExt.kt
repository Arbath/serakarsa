package com.teknohole.serakarsa.core.common.utils

import com.teknohole.serakarsa.core.common.result.UiResource

inline fun <T> UiResource<T>.mapData(
    transform: (T) -> T
): UiResource<T> {
    return when (this) {
        is UiResource.Success -> {
            UiResource.Success(
                data = transform(data)
            )
        }

        is UiResource.Error -> {
            UiResource.Error(
                message = message,
                previousData = previousData?.let(transform)
            )
        }

        is UiResource.Loading -> {
            UiResource.Loading(
                previousData = previousData?.let(transform)
            )
        }
    }
}

fun <T> UiResource<T>.dataOrNull(): T? {
    return when (this) {
        is UiResource.Success -> data
        is UiResource.Error -> previousData
        is UiResource.Loading -> previousData
    }
}