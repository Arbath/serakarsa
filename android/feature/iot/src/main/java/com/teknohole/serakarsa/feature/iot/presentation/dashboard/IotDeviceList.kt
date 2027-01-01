package com.teknohole.serakarsa.feature.iot.presentation.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teknohole.serakarsa.core.common.result.UiResource
import com.teknohole.serakarsa.core.common.utils.dataOrNull
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaChip
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaEmptyState
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaShimmerPlaceholder
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaSnackBarVisuals
import com.teknohole.serakarsa.core.designsystem.components.SnackBarType
import com.teknohole.serakarsa.core.designsystem.icons.FluentuiSystemIconsIot
import com.teknohole.serakarsa.core.designsystem.theme.SerakarsaTheme
import com.teknohole.serakarsa.core.designsystem.utils.asString
import com.teknohole.serakarsa.core.designsystem.utils.rememberShimmerProgress
import com.teknohole.serakarsa.core.domain.model.iot.DummyIoTDeviceSensors
import com.teknohole.serakarsa.core.domain.model.iot.DummyIoTDevices
import com.teknohole.serakarsa.core.domain.model.iot.IotDevice
import com.teknohole.serakarsa.feature.iot.R
import com.teknohole.serakarsa.feature.iot.presentation.dashboard.components.DialogEditDeviceName
import com.teknohole.serakarsa.feature.iot.presentation.dashboard.components.IotDeviceItem
import com.teknohole.serakarsa.feature.iot.presentation.dashboard.components.IotDeviceItemSkeleton

@Composable
fun IotDashboardViewModel.IotDeviceList(
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    onNavigateToDetail: (String) -> Unit = {},
) {
    val uiState by uiState.collectAsState()

    val context = LocalContext.current

    LaunchedEffect(this) {
        uiEvent.collect { event ->
            when (event) {
                is IotDashboardUiEvent.ShowSuccessSnackbar -> {
                    snackbarHostState.showSnackbar(
                        visuals = SerakarsaSnackBarVisuals(
                            message = event.message.asString(context),
                            type = SnackBarType.SUCCESS
                        )
                    )
                }

                is IotDashboardUiEvent.ShowErrorSnackbar -> {
                    snackbarHostState.showSnackbar(
                        visuals = SerakarsaSnackBarVisuals(
                            message = event.message.asString(context),
                            type = SnackBarType.ERROR
                        )
                    )
                }

                is IotDashboardUiEvent.ShowWarningSnackbar -> {
                    snackbarHostState.showSnackbar(
                        visuals = SerakarsaSnackBarVisuals(
                            message = event.message.asString(context),
                            type = SnackBarType.WARNING
                        )
                    )
                }
            }
        }
    }

    uiState.IotDashboardContent(
        modifier = modifier,
        onNavigateToDetail = onNavigateToDetail,
        onRefresh = { fetchIotDevices(forceRefresh = true) },
        onEditDeviceName = this::showUpdateNameDialog
    )
    DialogEditDeviceName(
        visible = uiState.showUpdateNameDialog,
        isUpdating = uiState.isUpdatingDeviceName,
        formField = uiState.nameUpdateForm,
        onValueChange = this::updateDeviceNameFormField,
        onDismissRequest = this::dismissUpdateNameDialog,
        onConfirm = this::submitUpdateDevice,
    )
}

@Composable
private fun IotDashboardUiState.IotDashboardContent(
    modifier: Modifier = Modifier,
    onNavigateToDetail: (String) -> Unit = {},
    onRefresh: () -> Unit = {},
    onEditDeviceName: (IotDevice) -> Unit = {}
) {
    val devices = devicesState.dataOrNull()
    val shimmerProgress = rememberShimmerProgress()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(color = MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.iot_device_list_title),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f)
            )
            if (devices != null) {
                SerakarsaChip(
                    text = stringResource(R.string.iot_device_list_count, devices.size),
                    surfaceColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.1f),
                    onSurfaceColor = MaterialTheme.colorScheme.primary
                )
            } else if (devicesState is UiResource.Loading) {
                SerakarsaShimmerPlaceholder(
                    shimmerProgress,
                    modifier = Modifier
                        .height(18.dp)
                        .width(65.dp)
                )
            }
        }

        PullToRefreshBox(
            isRefreshing = devicesState is UiResource.Loading && devicesState.previousData != null,
            onRefresh = onRefresh
        ) {
            if (devices != null && devices.isEmpty()) {
                SerakarsaEmptyState(
                    icon = FluentuiSystemIconsIot,
                    title = stringResource(R.string.iot_device_list_empty),
                    description = stringResource(R.string.iot_device_list_hint),
                    modifier = Modifier.fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 80.dp)
                )
                return@PullToRefreshBox
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when {
                    devices == null && devicesState is UiResource.Error -> item {
                        Text(
                            devicesState.message.asString(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    devices == null -> items(3) { IotDeviceItemSkeleton(shimmerProgress) }
                    else -> items(devices, key = { it.device.id }) { item ->
                        IotDeviceItem(
                            deviceUiItem = item,
                            shimmerProgress = shimmerProgress,
                            onNavigateToDetail = { onNavigateToDetail(item.device.id) },
                            onEditDeviceName = { onEditDeviceName(item.device) }
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun IotDeviceListPreview() {
    SerakarsaTheme {
        createIotDashboardPreviewState().IotDashboardContent()
    }
}

private fun createIotDashboardPreviewState() = IotDashboardUiState(
    devicesState = UiResource.Success(
        listOf(
            IotDeviceUiItem(
                device = DummyIoTDevices[0],
                sensorsState = UiResource.Success(
                    DummyIoTDeviceSensors
                )
            ),
            IotDeviceUiItem(
                device = DummyIoTDevices[1],
                sensorsState = UiResource.Success(
                    DummyIoTDeviceSensors
                )
            )
        )
    )
)
