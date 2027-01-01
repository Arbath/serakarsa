package com.teknohole.serakarsa.core.designsystem.components

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarVisuals

enum class SnackBarType {
    SUCCESS, ERROR, INFO, WARNING
}

class SerakarsaSnackBarVisuals(
    override val message: String,
    override val actionLabel: String? = null,
    override val duration: SnackbarDuration = SnackbarDuration.Short,
    override val withDismissAction: Boolean = false,
    val type: SnackBarType
) : SnackbarVisuals