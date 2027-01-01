package com.teknohole.serakarsa.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color

enum class IconRole { Action, Neutral, Danger, Warning }

data class IconColors(val foreground: Color, val background: Color)

fun ColorScheme.iconColors(role: IconRole): IconColors = when (role) {
    IconRole.Action -> IconColors(primary, actionBackground)
    IconRole.Neutral -> IconColors(onSurfaceVariant, surfaceVariant)
    IconRole.Danger -> IconColors(error, dangerBackground)
    IconRole.Warning -> IconColors(warningForeground, warningBackground)
}
