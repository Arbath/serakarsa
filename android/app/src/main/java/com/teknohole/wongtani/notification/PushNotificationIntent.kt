package com.teknohole.serakarsa.notification

object PushNotificationIntent {
    /**
     * Menandai Intent yang dibuka dari tray. Payload `notification` saat app di
     * background tidak memicu `onMessageReceived`, jadi inbox diisi dari sini.
     */
    const val EXTRA_FROM_NOTIFICATION = "extra_from_notification"
}