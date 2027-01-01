package com.teknohole.serakarsa.core.common.log

import android.util.Log

/**
 * Pembungkus Log yang aman dipanggil dari unit test JVM (android.util.Log tidak
 * tersedia di sana). Jangan pernah mencatat token atau kredensial di sini.
 */
object AppLog {

    @Volatile
    var enabled: Boolean = !isUnitTest()

    fun d(tag: String, message: String) {
        if (enabled) runCatching { Log.d(tag, message) }
    }

    fun w(tag: String, message: String) {
        if (enabled) runCatching { Log.w(tag, message) }
    }

    private fun isUnitTest(): Boolean =
        System.getProperty("java.class.path")?.contains("junit") == true
}