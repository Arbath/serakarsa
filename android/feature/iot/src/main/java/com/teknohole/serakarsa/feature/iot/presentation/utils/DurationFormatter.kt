package com.teknohole.serakarsa.feature.iot.presentation.utils

fun formatDurationText(totalSeconds: Long): String {
    val safeSeconds = totalSeconds.coerceAtLeast(0L)

    val hours = safeSeconds / 3600
    val minutes = (safeSeconds % 3600) / 60
    val seconds = safeSeconds % 60

    return buildList {
        if (hours > 0) add("$hours jam")
        if (minutes > 0) add("$minutes menit")
        if (seconds > 0) add("$seconds detik")
    }.joinToString(" ")
    
}