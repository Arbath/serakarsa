package com.teknohole.serakarsa.feature.iot.presentation.device.components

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
import androidx.compose.material3.IconButton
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
import com.teknohole.serakarsa.core.designsystem.components.iot.IotSensorItemCard
import com.teknohole.serakarsa.core.designsystem.icons.BootstrapDroplet
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsDeviceThermostat
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsEdit
import com.teknohole.serakarsa.core.designsystem.icons.sensors
import com.teknohole.serakarsa.core.designsystem.theme.SerakarsaTheme

@Composable
fun IotDeviceDetailSensorDHT22Item(
    sensorName: String,
    sensorData: IotDeviceSensorData.IotSensorDataDHT22,
    modifier: Modifier = Modifier,
    onEditClick: () -> Unit = {},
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
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    sensorName,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.size(6.dp))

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
            Spacer(Modifier.size(6.dp))
            IconButton(
                onClick = onEditClick
            ) {
                Icon(
                    MaterialSymbolsEdit,
                    contentDescription = "Edit Sensor",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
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
            )
            IotSensorItemCard(
                icon = BootstrapDroplet,
                title = "Kelembaban",
                data = "${sensorData.humidity}%"
            )
        }
        Spacer(Modifier.size(12.dp))

    }
}

@Preview(showBackground = true)
@Composable
private fun IotDeviceDetailDetailSensorDHT22Preview() {
    SerakarsaTheme {
        Box(Modifier.padding(10.dp)) {
            IotDeviceDetailSensorDHT22Item(
                sensorName = "Testing",
                sensorData = IotDeviceSensorData.IotSensorDataDHT22(
                    temperature = 20.0,
                    humidity = 50.0
                ),
            )
        }
    }
}