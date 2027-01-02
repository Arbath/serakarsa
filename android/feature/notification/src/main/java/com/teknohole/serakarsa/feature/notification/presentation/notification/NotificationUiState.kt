package com.teknohole.serakarsa.feature.notification.presentation.notification

import com.teknohole.serakarsa.core.common.utils.UiText
import com.teknohole.serakarsa.core.domain.model.notification.AppNotification
import com.teknohole.serakarsa.core.domain.model.notification.NotificationCategory
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class NotificationFilter(val category: NotificationCategory?) {
    ALL(null),
    PERSONAL(NotificationCategory.PERSONAL),
    PROMO(NotificationCategory.PROMO),
    SYSTEM(NotificationCategory.SYSTEM)
}

data class NotificationItemUiModel(
    val notification: AppNotification,
    val timeLabel: UiText,
    val isExiting: Boolean = false,
    val swipeAttempt: Int = 0
)

data class NotificationGroupUiModel(
    val label: UiText,
    val items: List<NotificationItemUiModel>
)

data class NotificationUiState(
    val groups: List<NotificationGroupUiModel> = emptyList(),
    val filter: NotificationFilter = NotificationFilter.ALL,
    val unreadCount: Int = 0,
    val isLoading: Boolean = true,
    val showPermissionBanner: Boolean = false,
    val showDeleteAllDialog: Boolean = false
) {
    val isEmpty: Boolean get() = groups.isEmpty()
}

internal enum class DateBucket { TODAY, YESTERDAY, OLDER }

internal fun bucketOf(date: Date, now: Date = Date()): DateBucket {
    val startOfToday = now.startOfDay()
    val startOfDate = date.startOfDay()
    val dayMs = 24L * 60 * 60 * 1000
    val diff = startOfToday - startOfDate
    return when {
        diff <= 0L -> DateBucket.TODAY
        diff <= dayMs -> DateBucket.YESTERDAY
        else -> DateBucket.OLDER
    }
}

private fun Date.startOfDay(): Long = Calendar.getInstance().apply {
    time = this@startOfDay
    set(Calendar.HOUR_OF_DAY, 0)
    set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
}.timeInMillis

internal fun formatAbsoluteDate(date: Date, locale: Locale = Locale.forLanguageTag("id-ID")): String =
    SimpleDateFormat("d MMM yyyy", locale).format(date)

/** "Baru saja", "5 mnt", "3 jam", atau jam:menit untuk hari sebelumnya. */
internal fun formatRelativeTime(date: Date, now: Date = Date()): String {
    val diffMs = (now.time - date.time).coerceAtLeast(0L)
    val minutes = diffMs / 60_000
    val hours = diffMs / 3_600_000
    return when {
        minutes < 1 -> "Baru saja"
        minutes < 60 -> "$minutes mnt"
        hours < 24 -> "$hours jam"
        else -> SimpleDateFormat("HH:mm", Locale.forLanguageTag("id-ID")).format(date)
    }
}