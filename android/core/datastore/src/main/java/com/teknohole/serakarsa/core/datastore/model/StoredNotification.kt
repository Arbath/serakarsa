package com.teknohole.serakarsa.core.datastore.model

/**
 * Bentuk notifikasi yang dipersistensikan di inbox lokal.
 * Sengaja datar (tanpa enum/tipe kompleks) agar aman di-serialisasi Gson.
 */
data class StoredNotification(
    val id: String,
    val title: String,
    val body: String,
    val category: String,
    val targetScreen: String? = null,
    val receivedAt: Long = 0L,
    val isRead: Boolean = false
)