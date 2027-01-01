package com.teknohole.serakarsa.core.designsystem.utils

import androidx.compose.ui.graphics.vector.ImageVector
import com.teknohole.serakarsa.core.domain.model.iot.IotDeviceFeature
import com.teknohole.serakarsa.core.designsystem.icons.BootstrapDroplet
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsDeviceThermostat
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsToggleOn
import com.teknohole.serakarsa.core.designsystem.icons.sensors
import com.teknohole.serakarsa.core.designsystem.icons.FluentuiSystemIconsIot

fun IotDeviceFeature.toIcon(): ImageVector {
    return when (this) {
        IotDeviceFeature.TEMPERATURE -> MaterialSymbolsDeviceThermostat
        IotDeviceFeature.HUMIDITY -> BootstrapDroplet
        IotDeviceFeature.RELAY -> MaterialSymbolsToggleOn
        IotDeviceFeature.TELEMETRY -> sensors
        else -> FluentuiSystemIconsIot
    }
}