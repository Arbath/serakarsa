package com.teknohole.serakarsa.feature.aichat.domain.model

import java.time.LocalDateTime
import java.time.ZoneId

data class ChatMessage(
    val id: String,
    val text: String,
    val isUser: Boolean,
    val timestamp: Long
)

fun createDummyChats(): List<ChatMessage> {
    val zoneId = ZoneId.systemDefault()

    // Helper untuk membuat timestamp spesifik berdasarkan LocalDateTime
    fun toMillis(year: Int, month: Int, day: Int, hour: Int, minute: Int): Long {
        return LocalDateTime.of(year, month, day, hour, minute)
            .atZone(zoneId)
            .toInstant()
            .toEpochMilli()
    }

    return listOf(
        // --- 2 Hari yang Lalu (18 Oktober 2026) ---
        ChatMessage(
            id = "1",
            text = "Halo Farhan! Saya Serakarsa AI Assistant. Terhubung langsung dengan sistem IoT Smart Greenhouse #01.",
            isUser = false,
            timestamp = toMillis(2026, 10, 18, 14, 20)
        ),
        ChatMessage(
            id = "2",
            text = "Apakah sistem irigasi otomatis sudah aktif?",
            isUser = true,
            timestamp = toMillis(2026, 10, 18, 14, 22)
        ),

        // --- Kemarin (19 Oktober 2026) ---
        ChatMessage(
            id = "3",
            text = "Laporan harian: Suhu rata-rata 27.5°C, kelembapan 65%. Semua relay berjalan normal.",
            isUser = false,
            timestamp = toMillis(2026, 10, 19, 18, 0)
        ),

        // --- Hari Ini (20 Oktober 2026) ---
        ChatMessage(
            id = "4",
            text = "Bagaimana status greenhouse pagi ini? Apakah kelembapan tanah cukup?",
            isUser = true,
            timestamp = toMillis(2026, 10, 20, 8, 30)
        ),
        ChatMessage(
            id = "5",
            text = "Berdasarkan telemetri sensor 2 menit lalu, kondisi umum stabil, namun kelembapan sedikit di bawah batas anjuran.",
            isUser = false,
            timestamp = toMillis(2026, 10, 20, 8, 31)
        ),
        ChatMessage(
            id = "6",
            text = "Tolong jadwalkan @Relay_Pompa_1 untuk menyala setiap jam 8 pagi.",
            isUser = true,
            timestamp = toMillis(2026, 10, 20, 9, 15)
        ),
        ChatMessage(
            id = "7",
            text = "Tentu Farhan! Saya telah menyusun konfigurasi jadwal otomatis berdasarkan perintah Anda.",
            isUser = false,
            timestamp = toMillis(2026, 10, 20, 9, 16)
        )
    )
}