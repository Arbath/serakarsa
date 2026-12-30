package com.teknohole.core.common.result

import com.teknohole.core.common.error.Error

sealed class Resource<out T, out E : Error> {
    data class Success<out T>(val data: T) : Resource<T, Nothing>()
    data class Error<out E : com.teknohole.core.common.error.Error>(val error: E) :
        Resource<Nothing, E>()

    data object Loading : Resource<Nothing, Nothing>()
}