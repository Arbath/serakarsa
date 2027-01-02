package com.teknohole.serakarsa.feature.aichat

import com.google.gson.JsonParser
import com.teknohole.serakarsa.feature.aichat.domain.model.AiStreamEvent
import com.teknohole.serakarsa.feature.aichat.domain.model.AiStreamEventType.TOOL_CALL
import com.teknohole.serakarsa.feature.aichat.domain.model.AiStreamEventType.TOOL_RESULT
import com.teknohole.serakarsa.feature.aichat.presentation.aichat.AiToolActivity
import com.teknohole.serakarsa.feature.aichat.presentation.aichat.AiToolStatus
import com.teknohole.serakarsa.feature.aichat.presentation.aichat.applyToolEvent
import com.teknohole.serakarsa.feature.aichat.presentation.aichat.finishTools
import org.junit.Assert.assertEquals
import org.junit.Test

class AiToolActivityTest {
    @Test
    fun recognizesBackendCallsFromContent() {
        val expected = mapOf(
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
        expected.forEach { (name, label) ->
            val call = devices.copy(content = name, metadata = JsonParser.parseString("""{"id":"a"}"""))
            val activity = emptyList<AiToolActivity>().applyToolEvent(call).single()
            assertEquals(name, label, activity.label)
            assertEquals("a", activity.id)
        }
    }

    @Test
    fun repeatedToolCallsMatchByIdEvenWhenResultsArriveInReverse() {
        val first = devices.copy(content = "tool_get_sensors", metadata = JsonParser.parseString("""{"id":"a"}"""))
        val second = first.copy(sequence = 2, metadata = JsonParser.parseString("""{"id":"b"}"""))
        val calls = emptyList<AiToolActivity>().applyToolEvent(first).applyToolEvent(second)
        val result = second.copy(type = TOOL_RESULT, sequence = 3, content = "",
            metadata = JsonParser.parseString("""{"tool":"tool_get_sensors","tool_call_id":"b","success":true}"""))
        val updated = calls.applyToolEvent(result).applyToolEvent(result)
        assertEquals(listOf(AiToolStatus.Running, AiToolStatus.Success), updated.map { it.status })
    }

    private val devices = AiStreamEvent("m", TOOL_CALL, "",
        JsonParser.parseString("""{"tool_name":"get_devices","tool_call_id":"a"}"""), "", 1)
    private val schedules = devices.copy(sequence = 2,
        metadata = JsonParser.parseString("""{"tool":"list_schedules","call_id":"b"}"""))
    private val active = emptyList<AiToolActivity>().applyToolEvent(devices).applyToolEvent(schedules)

    @Test
    fun matchesReverseOrderAndRetainsFinishedActivities() {
        val second = schedules.copy(type = TOOL_RESULT, sequence = 3,
            metadata = JsonParser.parseString("""{"call_id":"b","success":false}"""))
        val first = devices.copy(type = TOOL_RESULT, sequence = 4,
            metadata = JsonParser.parseString("""{"tool_call_id":"a","success":true}"""))
        val finished = active.applyToolEvent(second).applyToolEvent(first).finishTools()
        assertEquals(listOf("Mengecek perangkat", "Mengecek jadwal"), finished.map { it.label })
        assertEquals(listOf(AiToolStatus.Success, AiToolStatus.Failed), finished.map { it.status })
    }

    @Test
    fun ignoresReplayAndAmbiguousResults() {
        assertEquals(active, active.applyToolEvent(devices))
        assertEquals(active, active.applyToolEvent(devices.copy(sequence = 3)))
        assertEquals(active, active.applyToolEvent(devices.copy(type = TOOL_RESULT, sequence = 4, metadata = null)))
        assertEquals(listOf(AiToolStatus.Unconfirmed, AiToolStatus.Unconfirmed), active.finishTools().map { it.status })
    }

    @Test
    fun unknownToolUsesNeutralLabelAndNeverShowsFalseSuccess() {
        val call = devices.copy(metadata = null)
        val items = emptyList<AiToolActivity>().applyToolEvent(call)
            .applyToolEvent(call.copy(type = TOOL_RESULT, sequence = 2))
        assertEquals("Aktivitas Sera", items.single().label)
        assertEquals(AiToolStatus.Unconfirmed, items.single().status)
    }
}
