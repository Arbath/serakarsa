package com.teknohole.serakarsa.feature.aichat.domain.model

data class Approval(
    val id: String,
    val messageId: String,
    val tool: String,
    val summary: String,
    val details: List<Pair<String, String>>,
    val expiresAt: Long?
)

data class ApprovalResult(val id: String, val status: String, val result: String)
