package com.teknohole.feature.iot.presentation.dashboard.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teknohole.core.common.result.UiResource
import com.teknohole.core.common.utils.dataOrNull
import com.teknohole.core.domain.model.iot.DummyIoTDeviceSensors
import com.teknohole.core.domain.model.iot.DummyIoTDevices
import com.teknohole.core.domain.model.iot.IotDeviceFeature
import com.teknohole.core.domain.model.iot.IotDeviceSensorData
import com.teknohole.designsystem.R
import com.teknohole.designsystem.components.MyTeknoholeBoxIcon
import com.teknohole.designsystem.components.MyTeknoholeCard
import com.teknohole.designsystem.components.MyTeknoholeChip
import com.teknohole.designsystem.components.MyTeknoholeDot
import com.teknohole.designsystem.components.MyTeknoholeOutlinedButton
import com.teknohole.designsystem.components.MyTeknoholeShimmerPlaceholder
import com.teknohole.designsystem.components.iot.IotDeviceSensorDHT22Item
import com.teknohole.designsystem.components.iot.IotDeviceSensorDHT22ItemSkeleton
import com.teknohole.designsystem.icons.MaterialSymbolsArrowForward
import com.teknohole.designsystem.icons.MaterialSymbolsEdit
import com.teknohole.designsystem.icons.PhosphorPlant
import com.teknohole.designsystem.theme.MyTeknoholeTheme
import com.teknohole.designsystem.theme.statusActiveGreenLight
import com.teknohole.designsystem.utils.asString
import com.teknohole.designsystem.utils.rememberShimmerProgress
import com.teknohole.designsystem.utils.toIcon
import com.teknohole.feature.iot.presentation.dashboard.IotDeviceUiItem

@Composable
fun IotDeviceItem(
    modifier: Modifier = Modifier,
    deviceUiItem: IotDeviceUiItem,
    shimmerProgress: State<Float>,
    onEditDeviceName: () -> Unit,
    onNavigateToDetail: () -> Unit = {},
) {
    val device = deviceUiItem.device

//    val isDeviceConnected = device.status == IotStatus.CONNECTED
    val isDeviceConnected = true
    val iconColor =
        if (isDeviceConnected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
    val iconBackgroundColor =
        if (isDeviceConnected) MaterialTheme.colorScheme.primary.copy(
            alpha = 0.1f
        ) else MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)

    val chipSurfaceColor =
        if (isDeviceConnected) statusActiveGreenLight.copy(alpha = 0.1f) else MaterialTheme.colorScheme.outline.copy(
            alpha = 0.1f
        )
    val chipOnSurfaceColor =
        if (isDeviceConnected) statusActiveGreenLight else MaterialTheme.colorScheme.outline
    val titleTextColor =
        if (isDeviceConnected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline

    MyTeknoholeCard(
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MyTeknoholeBoxIcon(
                    iconImageVector = PhosphorPlant,
                    contentDescription = stringResource(R.string.core_cd_icon_iot),
                    iconSize = 24,
                    boxInnerPadding = 20,
                    backgroundColor = iconBackgroundColor,
                    iconColor = iconColor,
                    useBorder = true,
                    borderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.05f),
                    borderWidth = 1,
                    shape = MaterialTheme.shapes.large
                )
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .clip(MaterialTheme.shapes.medium)
                            .clickable(
                                onClick = onEditDeviceName
                            )
                            .padding(
                                horizontal = 8.dp,
                                vertical = 4.dp
                            )
                    ) {
                        Text(
                            device.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = titleTextColor
                        )
                        Icon(
                            imageVector = MaterialSymbolsEdit,
                            contentDescription = null,
                            tint = if (isDeviceConnected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                    Text(
                        device.model,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }
                if (device.status != null)
                    MyTeknoholeChip(
                        text = device.status!!.label,
                        prefixIcon = { MyTeknoholeDot(color = chipOnSurfaceColor) },
                        surfaceColor = chipSurfaceColor,
                        onSurfaceColor = chipOnSurfaceColor
                    )
            }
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

            val hasSensorFeature =
                device.features.any { it == IotDeviceFeature.HUMIDITY || it == IotDeviceFeature.TEMPERATURE }

            if (hasSensorFeature) {
                val sensorState = deviceUiItem.sensorsState
                val sensors = sensorState.dataOrNull()
                val sensorCount = sensors?.size

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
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
                        when {
                            sensorCount != null && sensorCount > 0 -> {
                                MyTeknoholeChip(
                                    text = "1 dari $sensorCount modul",
                                    surfaceColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    onSurfaceColor = MaterialTheme.colorScheme.primary
                                )
                            }

                            deviceUiItem.sensorsState is UiResource.Loading && sensors == null -> {
                                MyTeknoholeShimmerPlaceholder(
                                    shimmerProgress,
                                    baseColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    modifier = Modifier.size(height = 18.dp, width = 50.dp)
                                )
                            }
                        }
                    }
                }

                when {
                    sensors == null -> {
                        when (sensorState) {
                            is UiResource.Error -> {
                                Text(
                                    text = sensorState.message.asString(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }

                            is UiResource.Loading -> {
                                IotDeviceSensorDHT22ItemSkeleton(
                                    shimmerProgress
                                )
                            }

                            is UiResource.Success -> Unit
                        }
                    }

                    sensors.isEmpty() -> {
                        Text(
                            text = "Belum ada modul sensor yang terhubung.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    else -> {
                        val firstSensor = sensors.first()
                        when (val sensorData = firstSensor.data) {
                            is IotDeviceSensorData.IotSensorDataDHT22 -> {
                                IotDeviceSensorDHT22Item(
                                    sensorName = firstSensor.name,
                                    sensorCount = sensors.size,
                                    sensorData = sensorData,
                                    isDeviceConnected = isDeviceConnected,
                                )
                            }

                            null -> {
                                Text(
                                    text = "Data sensor tidak tersedia.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

//                            else -> {
//                                Text(
//                                    text = "Jenis sensor belum didukung.",
//                                    style = MaterialTheme.typography.bodySmall,
//                                    color = MaterialTheme.colorScheme.onSurfaceVariant
//                                )
//                            }
                        }
                    }
                }
                if (sensorState is UiResource.Error && sensors != null) {
                    Text(
                        text = "Gagal memperbarui sensor: ${sensorState.message.asString()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

            }

            MyTeknoholeOutlinedButton(
                text = "Kelola Perangkat",
                suffixIcon = MaterialSymbolsArrowForward,
                iconSize = 18.dp,
                enabled = isDeviceConnected,
                onClick = onNavigateToDetail,
                verticalPadding = 12.dp,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}


@Preview(showBackground = true)
@Composable
private fun IotDeviceItemActivePreviewDark() {
    MyTeknoholeTheme(
        darkTheme = true
    ) {
        Box(Modifier.padding(10.dp)) {

            IotDeviceItem(
                deviceUiItem = createIotDeviceItemPreviewState(),
                shimmerProgress = rememberShimmerProgress(),
                onNavigateToDetail = {},
                onEditDeviceName = {}
            )
        }
    }
}


@Preview(showBackground = true)
@Composable
private fun IotDeviceItemActivePreviewLight() {
    MyTeknoholeTheme(
        darkTheme = false
    ) {
        Box(Modifier.padding(10.dp)) {

            IotDeviceItem(
                deviceUiItem = createIotDeviceItemPreviewState(),
                shimmerProgress = rememberShimmerProgress(),
                onNavigateToDetail = {},
                onEditDeviceName = {}
            )
        }
    }
}

// Menghasilkan UI state dummy untuk kebutuhan Preview.
private fun createIotDeviceItemPreviewState(
    deviceIndex: Int = 0
): IotDeviceUiItem {
    return IotDeviceUiItem(
        device = DummyIoTDevices[deviceIndex],

        // Bungkus dummy sensor menggunakan UiResource.Success.
        sensorsState = UiResource.Success(
            data = DummyIoTDeviceSensors
        )
    )
}