package com.teknohole.serakarsa.core.data.push

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.teknohole.serakarsa.core.datastore.AuthPreferencesImpl
import com.teknohole.serakarsa.core.network.AuthInterceptor
import com.teknohole.serakarsa.core.network.TokenAuthenticator
import com.teknohole.serakarsa.core.network.model.BaseResponse
import com.teknohole.serakarsa.core.network.source.remote.RefreshApiService
import com.teknohole.serakarsa.core.network.source.remote.RefreshTokenRequestDto
import com.teknohole.serakarsa.core.network.source.remote.RefreshTokenResponseDto
import java.io.IOException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class SessionRefreshTest {
    private val auth = AuthPreferencesImpl(ApplicationProvider.getApplicationContext<Context>())
    private val client = OkHttpClient.Builder()
        .addInterceptor(AuthInterceptor(auth))
        .addInterceptor { chain ->
            Response.Builder().request(chain.request()).protocol(Protocol.HTTP_1_1)
                .code(401).message("Unauthorized").body("".toResponseBody()).build()
        }.build()

    @Test
    fun onlyRejectedRefreshEndsSession() = runBlocking {
        for (status in listOf(null, 500, 401, 403)) {
            auth.saveTokens("access", "refresh")
            auth.finishCleanup()
            val api = object : RefreshApiService {
                override suspend fun refresh(
                    request: RefreshTokenRequestDto
                ): retrofit2.Response<BaseResponse<RefreshTokenResponseDto>> {
                    if (status == null) throw IOException("Offline")
                    return retrofit2.Response.error(status, "".toResponseBody())
                }
            }
            val request = Request.Builder().url("https://example.invalid/profile").build()
            client.newCall(request).execute().use {
                assertNull(TokenAuthenticator(auth, api).authenticate(null, it))
            }
            val session = auth.session.first()
            val rejected = status == 401 || status == 403
            assertEquals(rejected, session.expired)
            assertEquals(rejected, session.cleanupPending)
            assertEquals(!rejected, session.acceptsPush)
        }
    }
}
