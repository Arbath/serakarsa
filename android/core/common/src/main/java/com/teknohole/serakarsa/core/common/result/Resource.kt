package com.teknohole.serakarsa.core.common.result

import com.teknohole.serakarsa.core.common.error.Error

sealed class Resource<out T, out E : Error> {
    data class Success<out T>(val data: T) : Resource<T, Nothing>()
    data class Error<out E : com.teknohole.serakarsa.core.common.error.Error>(val error: E) :
        Resource<Nothing, E>()

    data object Loading : Resource<Nothing, Nothing>()
}