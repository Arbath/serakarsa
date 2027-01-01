package com.teknohole.serakarsa.core.domain.model.notification

import java.util.Date

enum class NotificationCategory(val value: String) {
    PERSONAL("personal"),
    PROMO("promo"),
    SYSTEM("system");

    companion object {
        /** Mapping dari field `type` pada payload FCM / API ke kategori lokal. */
        fun fromRaw(raw: String?): NotificationCategory =
            when (raw?.trim()?.lowercase()) {
                "promo", "promotion", "marketing" -> PROMO
                "personal", "account", "user", "private" -> PERSONAL
                else -> SYSTEM
            }
    }
}

data class AppNotification(
    val id: String,
    val title: String,
    val body: String,
    val category: NotificationCategory,
    val receivedAt: Date,
    val isRead: Boolean,
    /** Key `screen` pada payload push; hanya dipakai bila dikenali [NotificationDeepLink]. */
    val targetScreen: String? = null
)

/**
 * Deep link yang dikenal aplikasi. Nilai tak dikenal diabaikan.
 * Diambil dari contoh payload `data.screen` pada `openapi.yaml`.
 */
enum class NotificationDeepLink(val screen: String) {
    PROMO_DETAIL("promo-detail"),
    NOTIFICATION("notification");

    companion object {
        fun fromScreen(screen: String?): NotificationDeepLink? {
            val normalized = screen?.trim()?.lowercase() ?: return null
            return entries.firstOrNull { it.screen == normalized }
        }
    }
}