package com.teknohole.serakarsa.feature.aichat.presentation.aichat

import com.google.gson.JsonObject
import com.teknohole.serakarsa.feature.aichat.domain.model.AiStreamEvent
import com.teknohole.serakarsa.feature.aichat.domain.model.AiStreamEventType

private fun JsonObject?.field(vararg keys: String): String? =
    keys.firstNotNullOfOrNull { key ->
        this?.get(key)?.takeIf { it.isJsonPrimitive }?.asString?.trim()?.takeIf { it.isNotEmpty() }
    }

private val toolLabels = mapOf(
    "search_cultivation_guide" to "Mencari panduan budidaya",
    "tool_get_my_devices" to "Melihat perangkat saya",
    "tool_get_sensors" to "Membaca sensor",
    "tool_get_relay_status" to "Memeriksa status relay",
    "tool_get_schedules" to "Melihat jadwal",
    "tool_control_relay" to "Menyiapkan perintah relay",
    "tool_schedule_relay" to "Menyiapkan jadwal relay",
    "tool_edit_schedule" to "Menyiapkan perubahan jadwal",
    "tool_delete_schedule" to "Menyiapkan penghapusan jadwal",
    "tool_update_device" to "Memperbarui perangkat",
    "tool_update_sensor" to "Memperbarui sensor",
    "tool_update_relay" to "Memperbarui relay",
    "tool_unbind_device" to "Melepas tautan perangkat",
    "tool_get_my_profile" to "Melihat profil",
    "tool_update_my_profile" to "Memperbarui profil",
    "tool_request_reset_password_otp" to "Meminta kode reset kata sandi",
    "tool_reset_password_with_otp" to "Mengatur ulang kata sandi",
    "tool_list_my_notifications" to "Melihat notifikasi",
    "tool_mark_notification_read" to "Menandai notifikasi sudah dibaca",
    "tool_mark_all_notifications_read" to "Menandai semua notifikasi sudah dibaca",
    "tool_delete_notification" to "Menghapus notifikasi",
    "tool_send_notification" to "Mengirim notifikasi",
    "tool_list_fcm_devices" to "Melihat perangkat penerima notifikasi",
    "tool_delete_fcm_device" to "Menghapus perangkat penerima notifikasi",
    "tool_list_pending_approvals" to "Melihat permintaan persetujuan",
    "tool_confirm_pending_action" to "Mengonfirmasi tindakan",
    "tool_reject_pending_action" to "Menolak tindakan",
    "tool_admin_list_users" to "Melihat daftar pengguna",
    "tool_admin_create_user" to "Membuat pengguna",
    "tool_admin_delete_user" to "Menghapus pengguna",
    "tool_admin_reset_user_password" to "Mengatur ulang kata sandi pengguna",
    "tool_admin_list_all_devices" to "Melihat semua perangkat",
    "tool_admin_list_features" to "Melihat daftar fitur",
    "tool_broadcast_notification" to "Mengirim pengumuman",
)

private fun toolLabel(name: String?): String {
    toolLabels[name]?.let { return it }
    // Older streams use short aliases. Unknown tools must not expose raw call content.
    if (name?.startsWith("tool_") == true) return "Aktivitas Sera"
    val words = name.orEmpty().lowercase().split('_', '-', '.')
    return when {
        words.any { it in listOf("set", "control", "update", "delete", "create", "toggle") } ->
            "Memproses tindakan"
        words.any { it == "schedule" || it == "schedules" } -> "Mengecek jadwal"
        words.any { it == "sensor" || it == "sensors" } -> "Membaca sensor"
        words.any { it == "relay" || it == "relays" } -> "Mengecek relay"
        words.any { it == "device" || it == "devices" } -> "Mengecek perangkat"
        "sop" in words -> "Mencari SOP"
        else -> "Aktivitas Sera"
    }
}

private fun resultStatus(metadata: JsonObject?): AiToolStatus {
    val status = metadata.field("status")?.lowercase()
    val success = metadata.field("success", "ok")?.toBooleanStrictOrNull()
    return when {
        success == false || status in listOf("failed", "error", "failure") ||
            metadata.field("error")?.lowercase() !in listOf(null, "false") -> AiToolStatus.Failed
        success == true || status in listOf("ok", "success", "succeeded") -> AiToolStatus.Success
        else -> AiToolStatus.Unconfirmed
    }
}

internal fun List<AiToolActivity>.applyToolEvent(event: AiStreamEvent): List<AiToolActivity> {
    val metadata = event.metadata?.takeIf { it.isJsonObject }?.asJsonObject
    val isCall = event.type == AiStreamEventType.TOOL_CALL
    // Calls carry metadata.id, while results reference it via metadata.tool_call_id.
    val id = metadata.field("tool_call_id", "call_id") ?: if (isCall) metadata.field("id") else null
    val name = metadata.field("tool_name", "tool", "name")
        ?: if (isCall) event.content.trim().takeIf { it in toolLabels } else null
    val seq = event.sequence
    if (seq != null && any { it.callSequence == seq || it.resultSequence == seq }) return this

    if (event.type == AiStreamEventType.TOOL_CALL) {
        if (id != null && any { it.id == id }) return this
        return this + AiToolActivity(id, name, toolLabel(name), AiToolStatus.Running, seq)
    }
    if (event.type != AiStreamEventType.TOOL_RESULT) return this

    // Without an ID only match a single unambiguous outstanding call.
    val index = indices.singleOrNull { i ->
        val call = this[i]
        call.status == AiToolStatus.Running && when {
            id != null -> call.id == id
            name != null -> name == call.name
            else -> true
        }
    } ?: return this
    return mapIndexed { i, call ->
        if (index == i) call.copy(status = resultStatus(metadata), resultSequence = seq) else call
    }
}

internal fun List<AiToolActivity>.finishTools() = map {
    if (it.status == AiToolStatus.Running) it.copy(status = AiToolStatus.Unconfirmed) else it
}
