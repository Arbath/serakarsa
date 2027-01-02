package com.teknohole.serakarsa.core.domain.gateway

/**
 * Abstraksi Firebase Cloud Messaging. Kegagalan pengambilan token (mis. Google Play
 * Services tidak tersedia) dikembalikan sebagai null / false, bukan exception.
 */
interface PushMessagingGateway {
    fun setAutoInit(enabled: Boolean)
    fun clearNotifications()

    suspend fun getToken(): String?

    suspend fun deleteToken(): Boolean

    suspend fun subscribeToTopic(topic: String): Boolean

    suspend fun unsubscribeFromTopic(topic: String): Boolean

    val isAvailable: Boolean
}