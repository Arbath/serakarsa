package com.teknohole.serakarsa.core.network.di

import com.google.gson.Gson
import com.teknohole.serakarsa.core.datastore.AuthPreferences
import com.teknohole.serakarsa.core.network.BuildConfig
import com.teknohole.serakarsa.core.network.AuthInterceptor
import com.teknohole.serakarsa.core.network.TokenAuthenticator
import com.teknohole.serakarsa.core.network.source.remote.RefreshApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.sse.EventSource
import okhttp3.sse.EventSources
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Qualifier
import javax.inject.Singleton

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class CleanRetrofitClient

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class MainRetrofitClient

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class SseClient

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {


    @Provides
    @Singleton
    fun provideGson(): Gson {
        return Gson()
    }

    private fun OkHttpClient.Builder.withDebugLogging() = apply {
        if (BuildConfig.DEBUG) addInterceptor(DebugJsonInterceptor())
    }

    //    clean interceptor
    @CleanRetrofitClient
    @Provides
    @Singleton
    fun provideCleanOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .withDebugLogging()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @CleanRetrofitClient
    @Provides
    @Singleton
    fun provideCleanRetrofit(
        @CleanRetrofitClient okHttpClient: OkHttpClient
    ): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(
                GsonConverterFactory.create()
            ).build()
    }

    @Provides
    @Singleton
    fun provideRefreshApiService(
        @CleanRetrofitClient retrofit: Retrofit
    ): RefreshApiService {
        return retrofit.create(RefreshApiService::class.java)
    }

    //    main interceptor auth
    @Provides
    @Singleton
    fun provideTokenAuthenticator(
        authPreferences: AuthPreferences,
        refreshApiService: RefreshApiService
    ): TokenAuthenticator {
        return TokenAuthenticator(authPreferences, refreshApiService)
    }

    @MainRetrofitClient
    @Provides
    @Singleton
    fun provideMainOkHttpClient(
        authInterceptor: AuthInterceptor,
        tokenAuthenticator: TokenAuthenticator
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .authenticator(tokenAuthenticator)
            .withDebugLogging()
            .addInterceptor(SingleAttemptInterceptor())
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @MainRetrofitClient
    @Provides
    @Singleton
    fun provideMainRetrofit(
        @MainRetrofitClient okHttpClient: OkHttpClient
    ): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }


    @SseClient
    @Provides
    @Singleton
    fun provideSseOkHttpClient(
        @MainRetrofitClient mainOkHttpClient: OkHttpClient
    ): OkHttpClient {
        return mainOkHttpClient.newBuilder()
            .readTimeout(0, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun sseOkHttpClient(
        @SseClient sseOkHttpClient: OkHttpClient
    ): EventSource.Factory {
        return EventSources.createFactory(sseOkHttpClient)
    }
}