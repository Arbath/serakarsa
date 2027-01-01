package com.teknohole.serakarsa.feature.iot.presentation.device.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teknohole.serakarsa.core.designsystem.components.iot.IotDeviceSensorDHT22Item
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsEdit
import com.teknohole.serakarsa.core.designsystem.theme.SerakarsaTheme
import com.teknohole.serakarsa.core.domain.model.iot.IotDeviceSensorData

@Composable
fun IotDeviceDetailSensorDHT22Item(
    sensorName: String,
    sensorData: IotDeviceSensorData.IotSensorDataDHT22,
    modifier: Modifier = Modifier,
    onEditClick: () -> Unit = {},
) {
    IotDeviceSensorDHT22Item(
        sensorName = sensorName,
        sensorCount = 1,
        sensorData = sensorData,
        modifier = modifier
    ) {
        IconButton(onClick = onEditClick) {
            Icon(
                imageVector = MaterialSymbolsEdit,
                contentDescription = "Edit Sensor",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }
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