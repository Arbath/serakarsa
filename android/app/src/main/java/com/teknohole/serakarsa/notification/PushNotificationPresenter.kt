package com.teknohole.serakarsa.notification

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.teknohole.serakarsa.core.data.push.IncomingPushNotification
import com.teknohole.serakarsa.core.domain.model.notification.AppNotification
import com.teknohole.serakarsa.core.domain.model.notification.NotificationCategory
import com.teknohole.serakarsa.MainActivity
import com.teknohole.serakarsa.R
import com.teknohole.serakarsa.notification.PushNotificationIntent.EXTRA_FROM_NOTIFICATION

object PushNotificationPresenter {

    fun show(
        context: Context,
        notification: AppNotification,
        requestedChannelId: String? = null,
        extras: Map<String, String> = emptyMap()
    ) {
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return

        PushNotificationChannels.ensureCreated(context)

        val channelId = PushNotificationChannels.resolveChannelId(
            requested = requestedChannelId,
            category = notification.category
        )

        val contentIntent = PendingIntent.getActivity(
            context,
            notification.id.hashCode(),
            buildIntent(context, notification, extras),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_stat_name)
            .setContentTitle(notification.title.takeIf { it.isNotBlank() }
                ?: context.getString(R.string.notif_default_title))
            .setContentText(notification.body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(notification.body))
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .setPriority(priorityOf(notification.category))

        NotificationManagerCompat.from(context).notify(notification.id.hashCode(), builder.build())
    }

    private fun buildIntent(
        context: Context,
        notification: AppNotification,
        extras: Map<String, String>
    ): Intent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        putExtra(EXTRA_FROM_NOTIFICATION, true)
        putExtra(IncomingPushNotification.ID_KEY, notification.id)
        putExtra(IncomingPushNotification.TITLE_KEY, notification.title)
        putExtra(IncomingPushNotification.BODY_KEY, notification.body)
        putExtra(IncomingPushNotification.TYPE_KEY, notification.category.value)
        notification.targetScreen?.let { putExtra(IncomingPushNotification.SCREEN_KEY, it) }
        extras.forEach { (key, value) -> putExtra(key, value) }
    }

    private fun priorityOf(category: NotificationCategory): Int = when (category) {
        NotificationCategory.PERSONAL -> NotificationCompat.PRIORITY_HIGH
        else -> NotificationCompat.PRIORITY_DEFAULT
    }
}