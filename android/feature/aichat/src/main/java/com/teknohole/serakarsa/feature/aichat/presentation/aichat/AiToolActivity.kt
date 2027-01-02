package com.teknohole.serakarsa.feature.aichat.presentation.aichat

data class AiToolActivity(
    val id: String?,
    val name: String?,
    val label: String,
    val status: AiToolStatus,
    val callSequence: Int?,
    val resultSequence: Int? = null
)
