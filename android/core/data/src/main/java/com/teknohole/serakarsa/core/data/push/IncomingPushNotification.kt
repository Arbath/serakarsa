package com.teknohole.serakarsa.core.data.push

import com.teknohole.serakarsa.core.domain.model.notification.AppNotification
import com.teknohole.serakarsa.core.domain.model.notification.NotificationCategory
import java.util.Date

/**
 * Parser toleran untuk payload FCM. Struktur mengikuti `FcmMessage` pada `openapi.yaml`:
 * `notification.{title, body}` dan `data.{type, screen}`. Field yang hilang memakai
 * nilai default, tidak pernah melempar exception.
 */
object IncomingPushNotification {

    fun fromMessageData(
        data: Map<String, String>,
        messageId: String?,
        sentTime: Long?,
        fallbackTitle: String? = null,
        fallbackBody: String? = null
    ): AppNotification {
        val rawType = data[TYPE_KEY]?.takeIf { it.isNotBlank() }
        val category = NotificationCategory.fromRaw(rawType)

        val title = data[TITLE_KEY]?.takeIf { it.isNotBlank() }
            ?: fallbackTitle?.takeIf { it.isNotBlank() }
            ?: ""
        val body = data[BODY_KEY]?.takeIf { it.isNotBlank() }
            ?: fallbackBody?.takeIf { it.isNotBlank() }
            ?: ""

        return AppNotification(
            id = resolveId(data, messageId),
            title = title,
            body = body,
            category = category,
            receivedAt = Date(sentTime?.takeIf { it > 0 } ?: System.currentTimeMillis()),
            isRead = false,
            targetScreen = data[SCREEN_KEY]?.takeIf { it.isNotBlank() }
        )
    }

    /** Key payload untuk extras Intent saat notifikasi di-tap dari tray. */
    const val TYPE_KEY = "type"
    const val TITLE_KEY = "title"
    const val BODY_KEY = "body"
    const val SCREEN_KEY = "screen"
    const val ID_KEY = "notification_id"
    const val MESSAGE_ID_KEY = "message_id"

    private fun resolveId(data: Map<String, String>, messageId: String?): String =
        data[ID_KEY]?.takeIf { it.isNotBlank() }
            ?: messageId?.takeIf { it.isNotBlank() }
            ?: "${data[TYPE_KEY].orEmpty()}-${System.currentTimeMillis()}"
}