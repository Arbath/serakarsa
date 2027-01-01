package com.teknohole.serakarsa.core.domain.model.notification

/**
 * FCM hanya menerima `[a-zA-Z0-9-_.~%]` pada nama topic (maks 900 karakter).
 * Topic user id memakai user id apa adanya (tanpa prefix) sesuai permintaan produk,
 * sehingga validasi dilakukan di sini sebelum subscribe.
 */
object PushTopic {
    const val PROMO = "promo"
    const val SYSTEM = "system"

    private val ALLOWED = Regex("^[a-zA-Z0-9-_.~%]{1,900}$")

    fun personal(userId: String): String = userId.trim()

    fun isValid(topic: String?): Boolean = topic != null && ALLOWED.matches(topic)

    fun defaultTopics(): List<String> = listOf(PROMO, SYSTEM)
}