package com.teknohole.serakarsa.core.common.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun Date.toFormattedString(pattern: String = "dd MMM yyyy HH:mm"): String {
    val formatter = SimpleDateFormat(pattern, Locale("id", "ID"))
    return formatter.format(this)
}