package com.teknohole.serakarsa.navigation

/**
 * Permintaan membuka layar dari notifikasi tray. [screen] berisi key `data.screen`
 * pada payload; hanya nilai yang dikenal yang dipakai.
 */
data class NotificationOpenRequest(
    val screen: String?,
    val notificationId: String?
)