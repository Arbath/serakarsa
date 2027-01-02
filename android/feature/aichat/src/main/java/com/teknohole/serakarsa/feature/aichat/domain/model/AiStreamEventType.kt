package com.teknohole.serakarsa.feature.aichat.domain.model

enum class AiStreamEventType(val value: String) {
    CONNECTED("connected"),
    START("start"),
    TOKEN("token"),
    TOOL_CALL("tool_call"),
    TOOL_RESULT("tool_result"),
    APPROVAL_REQUIRED("approval_required"),
    APPROVAL_RESOLVED("approval_resolved"),
    DONE("done"),
    ERROR("error"),
    UNKNOWN("unknown");

    companion object {
        // Fungsi ini mencegah aplikasi crash jika backend mengirim tipe yang tidak dikenal
        fun fromValue(value: String?): AiStreamEventType {
            return entries.firstOrNull {
                it.value.equals(value?.trim(), ignoreCase = true)
            } ?: UNKNOWN
        }
    }
}