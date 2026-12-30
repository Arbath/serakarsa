package com.teknohole.feature.home.presentation.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teknohole.core.domain.model.iot.DummyIoTDeviceSensors
import com.teknohole.core.domain.model.iot.DummyIoTDevices
import com.teknohole.core.domain.model.iot.IotDeviceSensorData
import com.teknohole.designsystem.components.MyTeknoholeBoxIcon
import com.teknohole.designsystem.components.MyTeknoholeCard
import com.teknohole.designsystem.components.MyTeknoholeChip
import com.teknohole.designsystem.components.MyTeknoholeFilledButton
import com.teknohole.designsystem.components.MyTeknoholeShimmerPlaceholder
import com.teknohole.designsystem.components.iot.IotDeviceSensorDHT22Item
import com.teknohole.designsystem.components.iot.IotDeviceSensorDHT22ItemSkeleton
import com.teknohole.designsystem.icons.MaterialSymbolsArrowForward
import com.teknohole.designsystem.icons.PhosphorPlant
import com.teknohole.designsystem.theme.MyTeknoholeTheme
import com.teknohole.designsystem.utils.color
import com.teknohole.designsystem.utils.rememberShimmerProgress
import com.teknohole.designsystem.utils.toIcon
import com.teknohole.feature.home.R
import com.teknohole.feature.home.presentation.home.HomeIotDeviceUiItem

@Composable
fun HomeScreenIotItem(
    modifier: Modifier = Modifier,
    deviceItem: HomeIotDeviceUiItem? = null,

    onManageClick: () -> Unit = {}
) {
    val shimmerProgress = rememberShimmerProgress()

    if (deviceItem == null) {
        HomeScreenIoTEmptyItem(modifier = modifier, onManageClick = onManageClick)
        return
    }

    val device = deviceItem.device
    val statusColor =
        device.status?.color() ?: MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
    val statusLabel = device.status?.label ?: "Unknown"

    MyTeknoholeCard(modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "IOT DEVICE",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        MyTeknoholeChip(
                            statusLabel,
                            surfaceColor = statusColor.copy(alpha = 0.1f),
                            onSurfaceColor = statusColor,
                            prefixIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(color = statusColor)
                                )
                            }
                        )
                    }
                    Text(
                        device.name.ifBlank { stringResource(R.string.home_iot_dummy_device_name) },
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        if (device.serial.isNotBlank()) "${device.model} • ${device.serial}" else stringResource(
                            R.string.home_iot_dummy_device_desc
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                MyTeknoholeBoxIcon(
                    iconImageVector = PhosphorPlant,
                    contentDescription = stringResource(R.string.home_iot_cd_device_icon),
                    iconSize = 20,
                    boxInnerPadding = 15,
                    iconColor = MaterialTheme.colorScheme.primaryContainer,
                    backgroundColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.1f),
                    useBorder = false,
                )
            }

//            if (deviceItem.isSensorLoading) {
//                Row(
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .shimmer()
//                        .background(
//                            color = MaterialTheme.colorScheme.surfaceContainerLow,
//                            shape = MaterialTheme.shapes.small
//                        )
//                        .padding(8.dp),
//                    horizontalArrangement = Arrangement.spacedBy(8.dp)
//                ) {
//                    ShimmerPlaceholder(
//                        modifier = Modifier
//                            .weight(1f)
//                            .height(64.dp),
//                        shape = MaterialTheme.shapes.extraSmall
//                    )
//                    ShimmerPlaceholder(
//                        modifier = Modifier
//                            .weight(1f)
//                            .height(64.dp),
//                        shape = MaterialTheme.shapes.extraSmall
//                    )
//                }
//            } else {
//
//            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    "FITUR PERANGKAT",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(items = device.features, key = { it.value }) {
                        MyTeknoholeChip(
                            text = it.label,
                            surfaceColor = MaterialTheme.colorScheme.surfaceContainer,
                            prefixIcon = {
                                Icon(
                                    it.toIcon(),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        )
                    }
                }
            }
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val sensorCount = deviceItem.sensors.size
                val firstSensor = deviceItem.sensors.firstOrNull()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "SENSOR PREVIEW",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (deviceItem.isSensorLoading) {
                        MyTeknoholeShimmerPlaceholder(
                            shimmerProgress,
                            baseColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.size(height = 18.dp, width = 80.dp)
                        )
                    } else {
                        MyTeknoholeChip(
                            text = "1 dari $sensorCount modul",
                            surfaceColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            onSurfaceColor = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                when {
                    // Tampilkan skeleton ketika data sensor sedang dimuat.
                    deviceItem.isSensorLoading -> {
                        IotDeviceSensorDHT22ItemSkeleton(shimmerProgress)
                    }

                    // Tampilkan sensor pertama jika datanya tersedia.
                    firstSensor?.data is IotDeviceSensorData.IotSensorDataDHT22 -> {
                        IotDeviceSensorDHT22Item(
                            firstSensor.name,
                            sensorCount,
                            firstSensor.data as IotDeviceSensorData.IotSensorDataDHT22
                        )
                    }

                    // Tampilkan fallback jika perangkat belum memiliki sensor.
                    firstSensor == null -> {
                        Text(
                            text = "Belum ada modul sensor yang terhubung.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Sensor ada, tetapi jenis datanya belum didukung oleh preview.
                    else -> {
                        Text(
                            text = "Preview untuk jenis sensor ini belum tersedia.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
//                if (deviceItem.isSensorLoading){
//                    IotDeviceSensorDHT22ItemSkeleton(shimmerProgress)
//                } else {
//                    if (firstSensor == null) return@Column
//                    if (firstSensor.data is IotSensorDataDHT22) {
//                        IotDeviceSensorDHT22Item(
//                            firstSensor.name,
//                            sensorCount,
//                            firstSensor.data as IotSensorDataDHT22
//                        )
//                    }
//                }
            }

            MyTeknoholeFilledButton(
                text = stringResource(R.string.home_iot_action_manage),
                suffixIcon = MaterialSymbolsArrowForward,
                onClick = onManageClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
            )
        }
    }
}

@Composable
private fun HomeScreenIoTEmptyItem(
    modifier: Modifier = Modifier,
    onManageClick: () -> Unit = {}
) {
    MyTeknoholeCard(modifier.fillMaxWidth()) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MyTeknoholeBoxIcon(
                    iconImageVector = PhosphorPlant,
                    contentDescription = null,
                    iconSize = 20,
                    boxInnerPadding = 15,
                    iconColor = MaterialTheme.colorScheme.primaryContainer,
                    backgroundColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.1f),
                    useBorder = false,
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.home_service_iot_title),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        stringResource(R.string.home_no_device),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            MyTeknoholeFilledButton(
                text = stringResource(R.string.home_iot_action_manage),
                suffixIcon = MaterialSymbolsArrowForward,
                onClick = onManageClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
            )
        }
    }
}


@Preview(showBackground = true)
@Composable
private fun HomeScreenIotItemPreview() {
    MyTeknoholeTheme {
        Box(Modifier.padding(10.dp)) {
            HomeScreenIotItem(
                deviceItem = HomeIotDeviceUiItem(
                    device = DummyIoTDevices[0],
                    isSensorLoading = true,
                    sensors = listOf(DummyIoTDeviceSensors[0]),
                    sensorErrorMessage = null
                ),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenIotItemPreviewDark() {
    MyTeknoholeTheme(
        darkTheme = true
    ) {
        Box(Modifier.padding(10.dp)) {
            HomeScreenIotItem(
                deviceItem = HomeIotDeviceUiItem(
                    device = DummyIoTDevices[0],
                    isSensorLoading = false,
                    sensors = listOf(DummyIoTDeviceSensors[0]),
                    sensorErrorMessage = null
                ),
            )
        }
    }
}