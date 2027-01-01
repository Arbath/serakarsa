package com.teknohole.serakarsa.core.designsystem.utils

import androidx.compose.ui.graphics.Color
import com.teknohole.serakarsa.core.domain.model.iot.IotStatus
import com.teknohole.serakarsa.core.designsystem.theme.outlineLight
import com.teknohole.serakarsa.core.designsystem.theme.statusActiveGreenLight
import com.teknohole.serakarsa.core.designsystem.theme.statusDangerRedLight

fun IotStatus.color(): Color = when (this) {
    IotStatus.CONNECTED -> statusActiveGreenLight
    IotStatus.DISCONNECTED -> outlineLight
    IotStatus.SUSPENDED -> statusDangerRedLight
}