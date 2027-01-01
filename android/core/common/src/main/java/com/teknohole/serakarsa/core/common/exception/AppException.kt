package com.teknohole.serakarsa.core.common.exception

sealed class AppException(message: String, cause: Throwable? = null) : Exception(message, cause) {
    class NetworkException(message: String = "Tidak ada koneksi internet") : AppException(message)
    class ServerException(val code: Int, message: String) : AppException(message)
    class UnauthorizedException(message: String = "Sesi telah berakhir, silahkan login kembali") :
        AppException(message)

    class UnknownException(message: String = "Terjadi Kesalahan tidak terduga") :
        AppException(message)
}