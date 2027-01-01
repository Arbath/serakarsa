package com.teknohole.serakarsa.core.designsystem.components.iot

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaChip
import com.teknohole.serakarsa.core.designsystem.icons.sensors
import com.teknohole.serakarsa.core.designsystem.theme.Dimensions
import com.teknohole.serakarsa.core.designsystem.theme.SerakarsaTheme
import com.teknohole.serakarsa.core.designsystem.theme.cardTitle
import com.teknohole.serakarsa.core.domain.model.iot.IotDeviceSensorData

@Composable
fun IotDeviceSensorDHT22Item(
    sensorName: String,
    sensorCount: Int,
    sensorData: IotDeviceSensorData.IotSensorDataDHT22,
    modifier: Modifier = Modifier,
    isDeviceConnected: Boolean = true,
    action: (@Composable () -> Unit)? = null,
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
            .padding(Dimensions.cardGap),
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
            Spacer(Modifier.size(Dimensions.itemGap))
            FlowRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(Dimensions.itemGap),
                verticalArrangement = Arrangement.spacedBy(Dimensions.smallGap)
            ) {
                Text(
                    text = sensorName,
                    style = MaterialTheme.typography.cardTitle,
                    color = MaterialTheme.colorScheme.onSurface
                )
                SerakarsaChip(text = "DHT22")
            }
            action?.invoke()
        }
        Spacer(Modifier.size(Dimensions.cardGap))
        SensorReadings(sensorData, isDeviceConnected)
        if (sensorCount > 1) {
            Text(
                "+${sensorCount - 1} modul lainnya",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.End).padding(top = Dimensions.itemGap)
            )
        }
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