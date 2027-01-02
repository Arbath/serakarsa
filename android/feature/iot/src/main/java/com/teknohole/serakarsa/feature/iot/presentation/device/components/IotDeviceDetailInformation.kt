package com.teknohole.serakarsa.feature.iot.presentation.device.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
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
import com.teknohole.serakarsa.core.common.result.UiResource
import com.teknohole.serakarsa.core.common.utils.dataOrNull
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaCard
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaChip
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaEmptyState
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaPagerDotIndicator
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaResourceContent
import com.teknohole.serakarsa.core.designsystem.components.iot.IotDeviceSensorDHT22ItemSkeleton
import com.teknohole.serakarsa.core.designsystem.icons.sensors as SensorIcon
import com.teknohole.serakarsa.core.designsystem.theme.SerakarsaTheme
import com.teknohole.serakarsa.core.designsystem.utils.rememberShimmerProgress
import com.teknohole.serakarsa.core.domain.model.iot.DummyIoTDeviceSensors
import com.teknohole.serakarsa.core.domain.model.iot.IotDeviceSensor
import com.teknohole.serakarsa.core.domain.model.iot.IotDeviceSensorData
import com.teknohole.serakarsa.feature.iot.R as IotR

@Composable
fun IotDeviceDetailInformation(
    sensorsUiState: UiResource<List<IotDeviceSensor>>,
    shimmerProgress: State<Float>,
    modifier: Modifier = Modifier,
    onEditSensorClick: (sensorId: String, sensorName: String) -> Unit = {_, _ -> }
) {

    SerakarsaCard(modifier = modifier.fillMaxWidth()) {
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
                if (sensorCount != null && sensorCount > 0) {
                    SerakarsaChip(
                        text = "$sensorCount Modul Sensor"
                    )
                }
            }
            Spacer(Modifier.size(8.dp))

            SerakarsaResourceContent(
                resource = sensorsUiState,
                loading = { IotDeviceSensorDHT22ItemSkeleton(shimmerProgress) }
            ) { sensors ->
                if (sensors.isEmpty()) {
                    SerakarsaEmptyState(
                        icon = SensorIcon,
                        title = stringResource(IotR.string.iot_sensor_empty),
                        description = stringResource(IotR.string.iot_sensor_hint),
                        compact = true
                    )
                } else {

                    val pagerState = rememberPagerState {
                        sensors.size
                    }

                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.keepHorizontalGestures(),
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
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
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
        IotDeviceDetailInformation(
            sensorsUiState = UiResource.Success(DummyIoTDeviceSensors),
            shimmerProgress = rememberShimmerProgress()
        )
    }
}
