package com.teknohole.serakarsa.core.data.repository

import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.data.source.remote.api.GlobalIotApiService
import com.teknohole.serakarsa.core.data.source.remote.source.GlobalIotDeviceRemoteDataSourceImpl
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class RelayApiTest {
    @Test
    fun patchUsesUuidAndPreservesCachedPower() = runBlocking {
        val relay = """{"id":"uuid","device_id":"dev","relay":"R1","name":"Pompa","description":"A","status":"ON"}"""
        val changes = mutableListOf<String>()
        val client = OkHttpClient.Builder().addInterceptor { chain ->
            val request = chain.request()
            val data = when {
                request.method == "PATCH" -> {
                    assertEquals("/api/iot/device/dev/relay/uuid", request.url.encodedPath)
                    val buffer = Buffer()
                    request.body!!.writeTo(buffer)
                    changes.add(buffer.readUtf8())
                    relay.replace("ON", "OFF").replace("Pompa", "Air")
                }
                request.url.encodedPath.endsWith("/uuid") -> relay
                else -> "[$relay]"
            }
            Response.Builder().request(request).protocol(Protocol.HTTP_1_1).code(200).message("OK")
                .body("""{"success":true,"data":$data}""".toResponseBody("application/json".toMediaType()))
                .build()
        }.build()
        val service = Retrofit.Builder().baseUrl("https://example.invalid/api/").client(client)
            .addConverterFactory(GsonConverterFactory.create()).build().create(GlobalIotApiService::class.java)
        val repo = GlobalIotRepositoryImpl(GlobalIotDeviceRemoteDataSourceImpl(service, Dispatchers.IO))
        repo.getDeviceRelaysByDeviceId(true, "dev")
        assertTrue(repo.getRelay("dev", "uuid") is Resource.Success)
        assertTrue(repo.updateRelay("dev", "uuid", mapOf("name" to "Air")) is Resource.Success)
        val cached = (repo.getDeviceRelaysByDeviceId(false, "dev") as Resource.Success).data.single()
        assertTrue(cached.status)
        assertEquals("Air", cached.name)
        assertEquals(listOf("""{"name":"Air"}"""), changes)
    }
}
