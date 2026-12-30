package com.teknohole.designsystem.utils

import androidx.compose.ui.graphics.Color
import com.teknohole.core.domain.model.iot.IotStatus
import com.teknohole.designsystem.theme.outlineLight
import com.teknohole.designsystem.theme.statusActiveGreenLight
import com.teknohole.designsystem.theme.statusDangerRedLight

fun IotStatus.color(): Color = when (this) {
    IotStatus.CONNECTED -> statusActiveGreenLight
    IotStatus.DISCONNECTED -> outlineLight
    IotStatus.SUSPENDED -> statusDangerRedLight
}