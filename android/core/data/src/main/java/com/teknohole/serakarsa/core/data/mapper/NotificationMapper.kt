package com.teknohole.serakarsa.core.data.mapper

import com.teknohole.serakarsa.core.data.source.remote.dto.push.NotificationDto
import com.teknohole.serakarsa.core.datastore.model.StoredNotification
import com.teknohole.serakarsa.core.domain.model.notification.AppNotification
import com.teknohole.serakarsa.core.domain.model.notification.NotificationCategory
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

fun NotificationDto.toDomain(): AppNotification? {
    val notificationId = id ?: return null
    return AppNotification(
        id = notificationId,
        title = title.orEmpty(),
        body = body.orEmpty(),
        category = NotificationCategory.fromRaw(type),
        receivedAt = parseServerDate(createdAt),
        isRead = isRead ?: false,
        targetScreen = data?.get(PUSH_SCREEN_KEY)
    )
}

private const val PUSH_SCREEN_KEY = "screen"

/** `created_at` berupa ISO-8601 dengan offset; fallback ke waktu sekarang bila gagal. */
private fun parseServerDate(raw: String?): Date {
    if (raw.isNullOrBlank()) return Date()
    val formats = listOf(
        "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
        "yyyy-MM-dd'T'HH:mm:ssXXX",
        "yyyy-MM-dd HH:mm:ss"
    )
    for (pattern in formats) {
        try {
            return SimpleDateFormat(pattern, Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }.parse(raw) ?: continue
        } catch (_: ParseException) {
            continue
        }
    }
    return Date()
}

fun StoredNotification.toDomain(): AppNotification = AppNotification(
    id = id,
    title = title,
    body = body,
    category = NotificationCategory.fromRaw(category),
    receivedAt = Date(receivedAt),
    isRead = isRead,
    targetScreen = targetScreen
)

fun AppNotification.toStored(): StoredNotification = StoredNotification(
    id = id,
    title = title,
    body = body,
    category = category.value,
    targetScreen = targetScreen,
    receivedAt = receivedAt.time,
    isRead = isRead
)