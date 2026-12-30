package com.teknohole.feature.iot.presentation.dashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teknohole.core.common.result.UiResource
import com.teknohole.core.domain.model.iot.DummyIoTDeviceSensors
import com.teknohole.core.domain.model.iot.DummyIoTDevices
import com.teknohole.core.domain.model.iot.IotDevice
import com.teknohole.designsystem.components.MyTeknoholeBoxIcon
import com.teknohole.designsystem.components.MyTeknoholeCard
import com.teknohole.designsystem.components.MyTeknoholeChip
import com.teknohole.designsystem.components.MyTeknoholeShimmerPlaceholder
import com.teknohole.designsystem.components.MyTeknoholeSnackBar
import com.teknohole.designsystem.components.MyTeknoholeSnackBarVisuals
import com.teknohole.designsystem.components.SnackBarType
import com.teknohole.designsystem.icons.FluentuiSystemIconsIot
import com.teknohole.designsystem.icons.MaterialSymbolsKeyboardArrowDown
import com.teknohole.designsystem.theme.MyTeknoholeTheme
import com.teknohole.designsystem.utils.asString
import com.teknohole.designsystem.utils.rememberShimmerProgress
import com.teknohole.feature.iot.presentation.dashboard.components.DialogEditDeviceName
import com.teknohole.feature.iot.presentation.dashboard.components.IotDashboardTopBar
import com.teknohole.feature.iot.presentation.dashboard.components.IotDeviceItem
import com.teknohole.feature.iot.presentation.dashboard.components.IotDeviceItemSkeleton
import com.teknohole.designsystem.R as CoreR

@Composable
fun IotDashboardViewModel.IotDashboardScreen(
    modifier: Modifier = Modifier,
    onNavigateToDetail: (String) -> Unit = {},
    onNavigateBack: () -> Unit = {}
) {
    val uiState by uiState.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(this) {
        uiEvent.collect { event ->
            when (event) {
                is IotDashboardUiEvent.ShowSuccessSnackbar -> {
                    snackbarHostState.showSnackbar(
                        visuals = MyTeknoholeSnackBarVisuals(
                            message = event.message.asString(context),
                            type = SnackBarType.SUCCESS
                        )
                    )
                }

                is IotDashboardUiEvent.ShowErrorSnackbar -> {
                    snackbarHostState.showSnackbar(
                        visuals = MyTeknoholeSnackBarVisuals(
                            message = event.message.asString(context),
                            type = SnackBarType.ERROR
                        )
                    )
                }

                is IotDashboardUiEvent.ShowWarningSnackbar -> {
                    snackbarHostState.showSnackbar(
                        visuals = MyTeknoholeSnackBarVisuals(
                            message = event.message.asString(context),
                            type = SnackBarType.WARNING
                        )
                    )
                }
            }
        }
    }

    Scaffold(
        topBar = { IotDashboardTopBar(onNavigateBack = onNavigateBack) },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { snackBarData ->
                MyTeknoholeSnackBar(snackBarData = snackBarData)
            }
        },
        modifier = modifier
    ) { innerPadding ->
        uiState.IotDashboardContent(
            modifier = Modifier.padding(innerPadding),
            onNavigateToDetail = onNavigateToDetail,
            onRefresh = { fetchIotDevices(forceRefresh = true) },
            onEditDeviceName = this::showUpdateNameDialog
        )
    }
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
    var isExpanded by remember { mutableStateOf(false) }
    val shimmerProgress = rememberShimmerProgress()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(color = MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        val transition = updateTransition(
            isExpanded, "expand_transition"
        )
        val arrowRotation by transition.animateFloat(label = "arrow_rotation") { expanded ->
            if (expanded) 180f else 0f
        }
        MyTeknoholeCard(
            onClick = { isExpanded = !isExpanded }
        ) {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MyTeknoholeBoxIcon(
                        iconImageVector = FluentuiSystemIconsIot,
                        contentDescription = stringResource(CoreR.string.core_cd_icon_iot),
                        iconSize = 24,
                        boxInnerPadding = 20,
                        backgroundColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f),
                        iconColor = MaterialTheme.colorScheme.primary,
                        borderWidth = 1,
                        shape = MaterialTheme.shapes.large
                    )
                    Spacer(Modifier.size(14.dp))
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Manajemen Perangkat IoT", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "Pusat Kontrol Perangkat IoT Anda",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                    Spacer(Modifier.size(4.dp))
                    Icon(
                        imageVector = MaterialSymbolsKeyboardArrowDown,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.outline,
                        modifier = Modifier
                            .size(24.dp)
                            .rotate(arrowRotation)
                    )
                }
                transition.AnimatedVisibility(
                    visible = { targetExpanded -> targetExpanded },
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Text(
                        "Kelola, pantau, dan atur seluruh perangkat cerdas IoT yang telah Anda beli dari Serakarsa dalam satu dasbor terpadu. Hubungkan sensor, kontrol aktuator, dan konfigurasi penjadwalan otomatis secara real-time.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }
        }
        Spacer(Modifier.size(22.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,

            ) {
            Text(
                "Daftar Perangkat",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f)
            )
            val deviceCount = when (val state = devicesState) {
                is UiResource.Error -> state.previousData?.size
                is UiResource.Loading -> state.previousData?.size
                is UiResource.Success -> state.data.size
            }
            if (deviceCount != null) {
                MyTeknoholeChip(
                    text = "$deviceCount Perangkat",
                    surfaceColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.1f),
                    onSurfaceColor = MaterialTheme.colorScheme.primary
                )
            } else if (devicesState is UiResource.Loading) {
                MyTeknoholeShimmerPlaceholder(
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
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                item {
                    Spacer(Modifier.size(1.dp))
                }
                when (val state = devicesState) {
                    is UiResource.Error -> {
                        val prevData = state.previousData
                        if (prevData == null) {
                            item {
                                Text(
                                    state.message.asString(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        } else {
                            items(items = prevData, key = { it.device.id }) { uiItem ->
                                IotDeviceItem(
                                    deviceUiItem = uiItem,
                                    shimmerProgress = shimmerProgress,
                                    onNavigateToDetail = {
                                        onNavigateToDetail(uiItem.device.id)
                                    },
                                    onEditDeviceName = { onEditDeviceName(uiItem.device) }
                                )
                            }
                        }
                    }

                    is UiResource.Loading -> {
                        val prevData = state.previousData
                        if (prevData == null) {
                            items(count = 3, key = { it }) {
                                IotDeviceItemSkeleton(
                                    shimmerProgress
                                )
                            }
                        } else {
                            items(items = prevData, key = { it.device.id }) { uiItem ->
                                IotDeviceItem(
                                    deviceUiItem = uiItem,
                                    shimmerProgress = shimmerProgress,
                                    onNavigateToDetail = {
                                        onNavigateToDetail(uiItem.device.id)
                                    },
                                    onEditDeviceName = { onEditDeviceName(uiItem.device) }
                                )
                            }
                        }
                    }

                    is UiResource.Success -> {
                        items(items = state.data, key = { it.device.id }) { uiItem ->
                            IotDeviceItem(
                                deviceUiItem = uiItem,
                                shimmerProgress = shimmerProgress,
                                onNavigateToDetail = {
                                    onNavigateToDetail(uiItem.device.id)
                                },
                                onEditDeviceName = { onEditDeviceName(uiItem.device) }
                            )
                        }
                    }
                }
            }
        }
    }
}


@Preview(showSystemUi = true)
@Composable
private fun IotDashboardPreviewDark() {
    MyTeknoholeTheme(
        darkTheme = true
    ) {
        Scaffold(
            topBar = { IotDashboardTopBar() }
        ) { innerPadding ->
            createIotDashboardPreviewState().IotDashboardContent(
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Preview(showSystemUi = true)
@Composable
private fun IotDashboardPreviewLight() {
    MyTeknoholeTheme(
        darkTheme = false
    ) {
        Scaffold(
            topBar = { IotDashboardTopBar() }
        ) { innerPadding ->
            createIotDashboardPreviewState().IotDashboardContent(
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

// Menghasilkan UI state dummy untuk Preview dashboard.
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