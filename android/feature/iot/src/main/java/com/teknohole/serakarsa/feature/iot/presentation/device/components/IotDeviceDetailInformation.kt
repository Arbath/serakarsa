package com.teknohole.serakarsa.feature.iot.presentation.device.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.teknohole.serakarsa.core.common.result.UiResource
import com.teknohole.serakarsa.core.common.utils.dataOrNull
import com.teknohole.serakarsa.core.designsystem.R
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaBoxIcon
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaCard
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaChip
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaDot
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaEmptyState
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaPagerDotIndicator
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaShimmerPlaceholder
import com.teknohole.serakarsa.core.designsystem.components.iot.IotDeviceSensorDHT22ItemSkeleton
import com.teknohole.serakarsa.core.designsystem.icons.PhosphorPlant
import com.teknohole.serakarsa.core.designsystem.theme.SerakarsaTheme
import com.teknohole.serakarsa.core.designsystem.theme.statusActiveGreenLight
import com.teknohole.serakarsa.core.designsystem.utils.asString
import com.teknohole.serakarsa.core.designsystem.utils.rememberShimmerProgress
import com.teknohole.serakarsa.core.domain.model.iot.DummyIoTDeviceSensors
import com.teknohole.serakarsa.core.domain.model.iot.DummyIoTDevices
import com.teknohole.serakarsa.core.domain.model.iot.IotDevice
import com.teknohole.serakarsa.core.domain.model.iot.IotDeviceSensor
import com.teknohole.serakarsa.core.domain.model.iot.IotDeviceSensorData
import com.teknohole.serakarsa.core.designsystem.icons.sensors as SensorIcon
import com.teknohole.serakarsa.feature.iot.R as IotR

@Composable
fun IotDeviceDetailInformation(
    deviceUiState: UiResource<IotDevice>,
    sensorsUiState: UiResource<List<IotDeviceSensor>>,
    shimmerProgress: State<Float>,
    modifier: Modifier = Modifier,
    onEditSensorClick: (sensorId: String, sensorName: String) -> Unit = {_, _ -> }
) {

    val device = deviceUiState.dataOrNull()

//    val isDeviceConnected = deviceUiState.status == IotStatus.CONNECTED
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

    SerakarsaCard(
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                SerakarsaBoxIcon(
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
                Spacer(Modifier.size(14.dp))
                if (device != null) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            device.model,
                            style = MaterialTheme.typography.labelMedium,
                            color = titleTextColor
                        )
                        Text(
                            device.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = titleTextColor
                        )
                        Text(
                            "Serial: ${device.serial}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                    device.status?.let { status ->
                        SerakarsaChip(
                            text = status.label,
                            prefixIcon = { SerakarsaDot(color = chipOnSurfaceColor) },
                            surfaceColor = chipSurfaceColor,
                            onSurfaceColor = chipOnSurfaceColor,
                            modifier = Modifier.align(Alignment.Top)
                        )
                    }
                } else {
                    when (deviceUiState) {
                        is UiResource.Error -> {
                            Text(
                                text = deviceUiState.message.asString(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        is UiResource.Loading -> {
                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                SerakarsaShimmerPlaceholder(
                                    shimmerProgress,
                                    modifier = Modifier
                                        .height(12.dp)
                                        .width(45.dp),
                                    baseColor = MaterialTheme.colorScheme.surfaceContainerHigh
                                )
                                SerakarsaShimmerPlaceholder(
                                    shimmerProgress,
                                    modifier = Modifier
                                        .height(18.dp)
                                        .width(100.dp),
                                    baseColor = MaterialTheme.colorScheme.surfaceContainerHigh
                                )
                                SerakarsaShimmerPlaceholder(
                                    shimmerProgress,
                                    modifier = Modifier
                                        .height(14.dp)
                                        .width(60.dp),
                                    baseColor = MaterialTheme.colorScheme.surfaceContainerHigh
                                )
                            }
                            SerakarsaShimmerPlaceholder(
                                shimmerProgress,
                                modifier = Modifier
                                    .height(16.dp)
                                    .width(50.dp),
                                baseColor = MaterialTheme.colorScheme.surfaceContainerHigh
                            )
                        }

                        is UiResource.Success -> Unit
                    }
                }
            }

            val sensors = sensorsUiState.dataOrNull()
            val sensorCount = sensors?.size

            Column(
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Modul Sensor",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    when {
                        sensorCount != null && sensorCount > 0 -> {
                            SerakarsaChip(
                                text = "$sensorCount Modul Sensor"
                            )
                        }

                        sensorsUiState is UiResource.Loading && sensors == null -> {
                            SerakarsaShimmerPlaceholder(
                                shimmerProgress,
                                baseColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.size(height = 18.dp, width = 50.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.size(8.dp))

                when {
                    sensors == null -> {
                        when (sensorsUiState) {
                            is UiResource.Error -> {
                                Text(
                                    text = sensorsUiState.message.asString(),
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
                        SerakarsaEmptyState(
                            icon = SensorIcon,
                            title = stringResource(IotR.string.iot_sensor_empty),
                            description = stringResource(IotR.string.iot_sensor_hint),
                            compact = true
                        )
                    }

                    else -> {

                        val pagerState = rememberPagerState {
                            sensors.size
                        }

                        HorizontalPager(
                            state = pagerState,
                            key = { page -> sensors[page].id }
                        ) { page ->
                            val sensor = sensors[page]
                            when (val sensorData = sensor.data) {
                                is IotDeviceSensorData.IotSensorDataDHT22 -> {
                                    IotDeviceDetailSensorDHT22Item(
                                        sensorName = sensor.name,
                                        sensorData = sensorData,
                                        onEditClick = { onEditSensorClick(sensor.id, sensor.name) }
                                    )
                                }

                                null -> {
                                    Text(
                                        text = "Data sensor tidak tersedia.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        if (sensors.size > 1) {
                            Spacer(Modifier.size(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                SerakarsaPagerDotIndicator(
                                    pageCount = sensors.size,
                                    currentPage = pagerState.currentPage
                                )
                                Text(
                                    "Geser untuk modul sensor lainnya",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                                    color = MaterialTheme.colorScheme.outline
                                )
                            }
                        }
                    }
                }


            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun IotDeviceDetailInformationPreview() {
    SerakarsaTheme {
        Box(Modifier.padding(10.dp)) {
            val previewData = createIotDeviceDetailInformationPreviewData()
            IotDeviceDetailInformation(
                deviceUiState = previewData.device,
                sensorsUiState = previewData.sensors,
                shimmerProgress = rememberShimmerProgress()
            )
        }
    }
}

private data class IotDeviceDetailInformationPreviewData(
    val device: UiResource<IotDevice>,
    val sensors: UiResource<List<IotDeviceSensor>>
)

// Menghasilkan data dummy dengan kondisi Success.
private fun createIotDeviceDetailInformationPreviewData() =
    IotDeviceDetailInformationPreviewData(
        device = UiResource.Success(
            DummyIoTDevices[0]
        ),
        sensors = UiResource.Success(
            DummyIoTDeviceSensors
        )
    )
