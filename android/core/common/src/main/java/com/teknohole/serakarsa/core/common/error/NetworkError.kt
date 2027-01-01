package com.teknohole.serakarsa.core.common.error

sealed interface NetworkError : Error {
    data object RequestFailed : NetworkError
    data object ServerError : NetworkError
    data object TooManyRequest : NetworkError
    data object UnknownError : NetworkError
    data object Unauthorized : NetworkError
    data object Forbidden : NetworkError

    data class ApiMessage(val message: String) : NetworkError
}