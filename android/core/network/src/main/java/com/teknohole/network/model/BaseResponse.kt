package com.teknohole.network.model

data class BaseResponse<T>(
    val success: Boolean,
    val status: Int,
    val code: String?,
    val message: String?,
    val path: String?,
    val timestamp: String,
    val errors: String?,
    val data: T?
)
