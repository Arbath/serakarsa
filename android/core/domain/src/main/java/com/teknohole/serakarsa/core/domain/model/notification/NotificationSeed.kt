package com.teknohole.serakarsa.core.domain.model.notification

import java.util.Date

/**
 * Data contoh untuk memverifikasi inbox tanpa backend.
 * Hanya boleh dipakai dari build debug (lihat `NotificationViewModel`).
 */
object NotificationSeed {
    fun samples(now: Date = Date()): List<AppNotification> {
        val hour = 60L * 60 * 1000
        return listOf(
            AppNotification(
                id = "seed-personal-1",
                title = "Perangkat greenhouse tersambung",
                body = "Sensor DHT22 pada Greenhouse mengirim data suhu terbaru.",
                category = NotificationCategory.PERSONAL,
                receivedAt = Date(now.time - 5 * 60 * 1000),
                isRead = false
            ),
            AppNotification(
                id = "seed-promo-1",
                title = "Promo spesial hari ini",
                body = "Dapatkan diskon 20% untuk paket hosting tahunan.",
                category = NotificationCategory.PROMO,
                receivedAt = Date(now.time - 3 * hour),
                isRead = false,
                targetScreen = NotificationDeepLink.PROMO_DETAIL.screen
            ),
            AppNotification(
                id = "seed-system-1",
                title = "Pembaruan aplikasi",
                body = "Versi terbaru membawa perbaikan stabilitas notifikasi.",
                category = NotificationCategory.SYSTEM,
                receivedAt = Date(now.time - 26 * hour),
                isRead = true
            )
        )
    }
}