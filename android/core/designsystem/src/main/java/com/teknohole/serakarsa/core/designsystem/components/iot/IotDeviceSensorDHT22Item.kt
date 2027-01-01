package com.teknohole.serakarsa.core.designsystem.components.iot

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teknohole.serakarsa.core.domain.model.iot.IotDeviceSensorData
import com.teknohole.serakarsa.core.designsystem.icons.BootstrapDroplet
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsDeviceThermostat
import com.teknohole.serakarsa.core.designsystem.icons.sensors
import com.teknohole.serakarsa.core.designsystem.theme.SerakarsaTheme

@Composable
fun IotDeviceSensorDHT22Item(
    sensorName: String,
    sensorCount: Int,
    sensorData: IotDeviceSensorData.IotSensorDataDHT22,
    modifier: Modifier = Modifier,
    isDeviceConnected: Boolean = true,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .border(
                width = 0.5.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                shape = MaterialTheme.shapes.medium
            )
            .background(
                color = MaterialTheme.colorScheme.surfaceContainerLow
            )
            .padding(horizontal = 18.dp, vertical = 10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                sensors,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.size(6.dp))
            Text(
                sensorName,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .clip(
                        MaterialTheme.shapes.extraSmall
                    )
                    .border(
                        width = 0.5.dp,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                        shape = MaterialTheme.shapes.extraSmall
                    )
                    .background(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    )
                    .padding(4.dp)
            ) {
                Text(
                    "DHT22",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

        }
        Spacer(Modifier.size(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            IotSensorItemCard(
                icon = MaterialSymbolsDeviceThermostat,
                title = "Suhu",
                data = "${sensorData.temperature}°C",
                isEnabled = isDeviceConnected
            )
            IotSensorItemCard(
                isEnabled = isDeviceConnected,
                icon = BootstrapDroplet,
                title = "Kelembaban",
                data = "${sensorData.humidity}%"
            )
        }
        Spacer(Modifier.size(12.dp))
        if (sensorCount > 1)
            Text(
                "+${sensorCount - 1} modul lainnya",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline,
                modifier = Modifier.align(
                    Alignment.End
                )
            )
    }
}

@Preview(showBackground = true)
@Composable
private fun IotDeviceSensorDHT22ItemPreview() {
    SerakarsaTheme {
        Box(Modifier.padding(10.dp)) {
            IotDeviceSensorDHT22Item(
                sensorName = "Testing",
                sensorCount = 2,
                sensorData = IotDeviceSensorData.IotSensorDataDHT22(
                    temperature = 20.0,
                    humidity = 50.0
                ),
                isDeviceConnected = true
            )
        }
    }
}