package com.teknohole.serakarsa.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import com.teknohole.serakarsa.core.domain.model.notification.NotificationCategory
import com.teknohole.serakarsa.R

object PushNotificationChannels {
    const val SYSTEM = "serakarsa_system"
    const val PROMO = "serakarsa_promo"
    const val PERSONAL = "serakarsa_personal"

    /** Channel yang dipakai bila payload tidak membawa `android.notification.channel_id`. */
    fun forCategory(category: NotificationCategory): String = when (category) {
        NotificationCategory.PROMO -> PROMO
        NotificationCategory.PERSONAL -> PERSONAL
        NotificationCategory.SYSTEM -> SYSTEM
    }

    fun resolveChannelId(requested: String?, category: NotificationCategory): String =
        requested?.takeIf { it == SYSTEM || it == PROMO || it == PERSONAL }
            ?: forCategory(category)

    fun ensureCreated(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return

        create(
            context = context,
            manager = manager,
            id = SYSTEM,
            nameRes = R.string.notif_channel_system,
            descriptionRes = R.string.notif_channel_system_desc,
            importance = NotificationManager.IMPORTANCE_DEFAULT
        )
        create(
            context = context,
            manager = manager,
            id = PROMO,
            nameRes = R.string.notif_channel_promo,
            descriptionRes = R.string.notif_channel_promo_desc,
            importance = NotificationManager.IMPORTANCE_DEFAULT
        )
        create(
            context = context,
            manager = manager,
            id = PERSONAL,
            nameRes = R.string.notif_channel_personal,
            descriptionRes = R.string.notif_channel_personal_desc,
            importance = NotificationManager.IMPORTANCE_HIGH
        )
    }

    private fun create(
        context: Context,
        manager: NotificationManager,
        id: String,
        nameRes: Int,
        descriptionRes: Int,
        importance: Int
    ) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        if (manager.getNotificationChannel(id) != null) return

        val channel = NotificationChannel(id, context.getString(nameRes), importance).apply {
            description = context.getString(descriptionRes)
        }
        manager.createNotificationChannel(channel)
    }
}