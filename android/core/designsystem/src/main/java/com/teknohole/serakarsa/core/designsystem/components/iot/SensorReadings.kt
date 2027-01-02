package com.teknohole.serakarsa.core.designsystem.components.iot

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.teknohole.serakarsa.core.designsystem.icons.BootstrapDroplet
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsDeviceThermostat
import com.teknohole.serakarsa.core.designsystem.theme.Dimensions
import com.teknohole.serakarsa.core.domain.model.iot.IotDeviceSensorData

@Composable
internal fun SensorReadings(
    data: IotDeviceSensorData.IotSensorDataDHT22,
    isEnabled: Boolean = true
) {
    val readings: @Composable (Modifier) -> Unit = { modifier ->
        IotSensorItemCard(
            modifier = modifier,
            icon = MaterialSymbolsDeviceThermostat,
            title = "Suhu",
            data = "${data.temperature}°C",
            isEnabled = isEnabled
        )
        IotSensorItemCard(
            modifier = modifier,
            icon = BootstrapDroplet,
            title = "Kelembapan",
            data = "${data.humidity}%",
            isEnabled = isEnabled
        )
    }

    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val gap = Arrangement.spacedBy(Dimensions.itemGap)
        if (maxWidth < 312.dp * LocalDensity.current.fontScale.coerceAtLeast(1f)) {
            Column(verticalArrangement = gap) { readings(Modifier.fillMaxWidth()) }
        } else {
            Row(horizontalArrangement = gap) { readings(Modifier.weight(1f)) }
        }
    }
}
