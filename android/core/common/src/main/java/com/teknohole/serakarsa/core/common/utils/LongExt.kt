package com.teknohole.serakarsa.core.common.utils

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

fun Long.toChatTimeFormat(): String {
    val formatter = DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault())
    return Instant.ofEpochMilli(this).atZone(ZoneId.systemDefault()).format(formatter)
}

fun Long.toDateHeaderFormat(): String {
    val messageDate = Instant.ofEpochMilli(this).atZone(ZoneId.systemDefault()).toLocalDate()

    val today = LocalDate.now()
    val yesterday = today.minusDays(1)

    return when (messageDate) {
        today -> "Hari Ini"
        yesterday -> "Kemarin"
        else -> {
            val formatter = DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale("id", "ID"))
            messageDate.format(formatter)
        }
    }
}