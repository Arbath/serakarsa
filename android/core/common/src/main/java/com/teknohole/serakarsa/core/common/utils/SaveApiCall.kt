package com.teknohole.serakarsa.core.common.utils

import com.teknohole.serakarsa.core.common.error.NetworkError
import com.teknohole.serakarsa.core.common.result.Resource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import okio.IOException
import org.json.JSONObject
import retrofit2.HttpException
import retrofit2.Response


@Suppress("UNCHECKED_CAST")
suspend inline fun <reified T> safeApiCall(
    dispatcher: CoroutineDispatcher,
    crossinline apiCall: suspend () -> Response<T>
): Resource<T, NetworkError> = safeApiCall(dispatcher, { null }, apiCall)

suspend inline fun <reified T> safeApiCall(
    dispatcher: CoroutineDispatcher,
    crossinline mapHttpError: (Int) -> NetworkError?,
    crossinline apiCall: suspend () -> Response<T>
): Resource<T, NetworkError> {
    return withContext(dispatcher) {
        try {
            val response = apiCall.invoke()

            if (response.isSuccessful) {
                val body = response.body()

                if (body != null) {
                    Resource.Success(body)
                } else {
                    if (isUnitType<T>()) {
                        Resource.Success(Unit as T)
                    } else if (response.code() == 204) {
                        Resource.Error(
                            NetworkError.ApiMessage(
                                "Response 204 tidak dapat dipetakan ke ${T::class.simpleName}"
                            )
                        )
                    } else {
                        Resource.Error(NetworkError.ApiMessage("Data tidak ditemukan (Response body null)"))
                    }
                }
            } else {
                val errorJsonString = response.errorBody()?.string()
                mapHttpError(response.code())?.let { return@withContext Resource.Error(it) }
                val errorMessage = parseBackendMessage(errorJsonString)

                when (response.code()) {
                    401 -> Resource.Error(NetworkError.Unauthorized)
                    403 -> Resource.Error(NetworkError.Forbidden)
                    429 -> Resource.Error(NetworkError.TooManyRequest)
                    500, 502, 503, 504 -> Resource.Error(NetworkError.ServerError)
                    else -> Resource.Error(
                        NetworkError.ApiMessage(
                            errorMessage ?: "Gagal memproses permintaan (Error ${response.code()})"
                        )
                    )
                }
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (_: IOException) {
            Resource.Error(NetworkError.RequestFailed)
        } catch (_: HttpException) {
            Resource.Error(NetworkError.UnknownError)
        } catch (_: Exception) {
            Resource.Error(NetworkError.UnknownError)
        }
    }
}


inline fun <reified T> isUnitType(): Boolean {
    return T::class == Unit::class
}


fun parseBackendMessage(errorJsonString: String?): String? {
    if (errorJsonString.isNullOrEmpty()) return null
    return try {
        val jsonObject = JSONObject(errorJsonString)
        jsonObject.getString("message")
    } catch (_: Exception) {
        null
    }
}