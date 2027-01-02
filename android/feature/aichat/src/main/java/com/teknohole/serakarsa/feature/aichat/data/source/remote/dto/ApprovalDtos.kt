package com.teknohole.serakarsa.feature.aichat.data.source.remote.dto

import com.google.gson.JsonObject
import com.google.gson.annotations.SerializedName
import com.teknohole.serakarsa.feature.aichat.domain.model.Approval
import com.teknohole.serakarsa.feature.aichat.domain.model.ApprovalResult
import java.time.Instant

data class PendingApprovalsDto(@SerializedName("approvals") val items: List<ApprovalDto>?)

data class ApprovalDto(
    @SerializedName("approval_id") val id: String?,
    @SerializedName("message_id") val messageId: String?,
    @SerializedName("tool_name") val tool: String?,
    @SerializedName("summary") val summary: String?,
    @SerializedName("args") val args: JsonObject?,
    @SerializedName("expires_at") val expiresAt: String?
) {
    fun toDomain(): Approval? {
        if (id.isNullOrBlank() || summary.isNullOrBlank()) return null
        val details = labels.mapNotNull { (key, label) ->
            val value = args?.get(key) ?: return@mapNotNull null
            when {
                value.isJsonPrimitive -> label to value.asString
                value.isJsonArray -> label to value.asJsonArray.filter { it.isJsonPrimitive }
                    .joinToString { it.asString }
                else -> null
            }
        }
        val expiry = expiresAt?.let { runCatching { Instant.parse(it).toEpochMilli() }.getOrDefault(0L) }
        return Approval(id, messageId.orEmpty(), tool.orEmpty(), summary, details, expiry)
    }

    private companion object {
        val labels = mapOf(
            "device_id" to "Perangkat", "name" to "Nama", "relay" to "Relay",
            "status" to "Status", "time" to "Waktu", "repeat" to "Pengulangan",
            "duration" to "Durasi (detik)"
        )
    }
}

data class ApprovalResolutionDto(
    @SerializedName("approval_id") val id: String?,
    @SerializedName("status") val status: String?,
    @SerializedName("result") val result: String?
) {
    fun toDomain(): ApprovalResult? {
        if (id.isNullOrBlank() || (status != "approved" && status != "rejected")) return null
        return ApprovalResult(id, status, result.orEmpty())
    }
}
