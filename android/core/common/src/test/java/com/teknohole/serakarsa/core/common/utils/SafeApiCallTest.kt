package com.teknohole.serakarsa.core.common.utils

import com.teknohole.serakarsa.core.common.error.NetworkError
import com.teknohole.serakarsa.core.common.result.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response

class SafeApiCallTest {

    @Test
    fun safeApiCall_http204WithUnit_returnsSuccessUnit() = runBlocking {
        val rawResponse = okhttp3.Response.Builder()
            .code(204)
            .message("No Content")
            .protocol(Protocol.HTTP_1_1)
            .request(Request.Builder().url("https://example.com/item").build())
            .build()

        val result = safeApiCall<Unit>(Dispatchers.Unconfined) {
            Response.success(null, rawResponse)
        }

        assertTrue(result is Resource.Success)
        assertEquals(Unit, (result as Resource.Success).data)
    }

    @Test
    fun safeApiCall_http200WithUnit_returnsSuccessUnit() = runBlocking {
        val result = safeApiCall<Unit>(Dispatchers.Unconfined) {
            Response.success(Unit)
        }

        assertTrue(result is Resource.Success)
        assertEquals(Unit, (result as Resource.Success).data)
    }

    @Test
    fun safeApiCall_http204WithNonUnit_returnsApiMessageErrorInsteadOfClassCast() = runBlocking {
        val rawResponse = okhttp3.Response.Builder()
            .code(204)
            .message("No Content")
            .protocol(Protocol.HTTP_1_1)
            .request(Request.Builder().url("https://example.com/item").build())
            .build()

        val result = safeApiCall<String>(Dispatchers.Unconfined) {
            Response.success(null, rawResponse)
        }

        assertTrue(result is Resource.Error)
        assertTrue((result as Resource.Error).error is NetworkError.ApiMessage)
    }

    @Test
    fun safeApiCall_http404_returnsApiMessageError() = runBlocking {
        val errorBody = """{"message":"Item tidak ditemukan"}"""
            .toResponseBody("application/json".toMediaType())

        val result = safeApiCall<Unit>(Dispatchers.Unconfined) {
            Response.error(404, errorBody)
        }

        assertTrue(result is Resource.Error)
        val error = (result as Resource.Error).error
        assertTrue(error is NetworkError.ApiMessage)
    }
}
