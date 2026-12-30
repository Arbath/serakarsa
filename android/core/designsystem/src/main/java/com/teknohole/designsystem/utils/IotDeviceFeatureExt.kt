package com.teknohole.designsystem.utils

import androidx.compose.ui.graphics.vector.ImageVector
import com.teknohole.core.domain.model.iot.IotDeviceFeature
import com.teknohole.designsystem.icons.BootstrapDroplet
import com.teknohole.designsystem.icons.MaterialSymbolsDeviceThermostat
import com.teknohole.designsystem.icons.MaterialSymbolsToggleOn

fun IotDeviceFeature.toIcon(): ImageVector {
    return when (this) {
        IotDeviceFeature.TEMPERATURE -> MaterialSymbolsDeviceThermostat
        IotDeviceFeature.HUMIDITY -> BootstrapDroplet
        IotDeviceFeature.RELAY -> MaterialSymbolsToggleOn
    }
}