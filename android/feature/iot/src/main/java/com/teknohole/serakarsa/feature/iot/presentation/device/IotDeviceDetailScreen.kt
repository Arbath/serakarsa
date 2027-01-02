package com.teknohole.serakarsa.feature.iot.presentation.device

import com.teknohole.serakarsa.core.domain.model.iot.IotRelay
import com.teknohole.serakarsa.feature.iot.presentation.device.components.RelayDetailSheet

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teknohole.serakarsa.core.common.result.UiResource
import com.teknohole.serakarsa.core.common.utils.dataOrNull
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaSegmentedTab
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaSnackBarVisuals
import com.teknohole.serakarsa.core.designsystem.components.SnackBarType
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsSchedule
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsToggleOn
import com.teknohole.serakarsa.core.designsystem.icons.add
import com.teknohole.serakarsa.core.designsystem.theme.SerakarsaTheme
import com.teknohole.serakarsa.core.designsystem.utils.rememberShimmerProgress
import com.teknohole.serakarsa.core.domain.model.iot.DummyIoTDeviceSensors
import com.teknohole.serakarsa.core.domain.model.iot.DummyIoTDevices
import com.teknohole.serakarsa.core.domain.model.iot.DummyIotRelays
import com.teknohole.serakarsa.feature.iot.domain.model.DummyIotRelaysSchedule
import com.teknohole.serakarsa.feature.iot.presentation.device.components.DialogDeleteDevice
import com.teknohole.serakarsa.feature.iot.presentation.device.components.DialogDeleteSchedule
import com.teknohole.serakarsa.feature.iot.presentation.device.components.DialogEditSensorName
import com.teknohole.serakarsa.feature.iot.presentation.device.components.IotDeviceDetailInformation
import com.teknohole.serakarsa.feature.iot.presentation.device.components.IotRelayControl
import com.teknohole.serakarsa.feature.iot.presentation.device.components.IotRelayScheduleControl
import kotlinx.coroutines.launch

private val tabs = listOf("Perangkat", "Jadwal")

@Composable
fun IotDeviceDetailScreen(
    modifier: Modifier = Modifier,
    viewModel: IotDeviceDetailViewModel,
    onNavigateBack: () -> Unit,
    onDeviceDeleted: (String) -> Unit = {},
    onNavigateToScheduleForm: (deviceId: String, scheduleId: String?) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    val pagerState = rememberPagerState { tabs.size }

    val shimmerProgress = rememberShimmerProgress()

    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is IotDeviceDetailUiEvent.ShowErrorSnackbar -> {
                    snackbarHostState.showSnackbar(
                        visuals = SerakarsaSnackBarVisuals(
                            message = event.message.asString(context),
                            type = SnackBarType.ERROR
                        )
                    )
                }

                is IotDeviceDetailUiEvent.ShowSuccessSnackbar -> {
                    snackbarHostState.showSnackbar(
                        visuals = SerakarsaSnackBarVisuals(
                            message = event.message.asString(context),
                            type = SnackBarType.SUCCESS
                        )
                    )
                }

                is IotDeviceDetailUiEvent.ShowWarningSnackbar -> {
                    snackbarHostState.showSnackbar(
                        visuals = SerakarsaSnackBarVisuals(
                            message = event.message.asString(context),
                            type = SnackBarType.WARNING
                        )
                    )
                }

                is IotDeviceDetailUiEvent.DeviceDeleted -> {
                    onDeviceDeleted(event.deviceId)
                }
            }
        }
    }

    Scaffold(
        topBar = {
            IotDeviceDetailTopBar(
                deviceUiState = uiState.deviceState,
                onNavigateBack = onNavigateBack,
                shimmerProgress = shimmerProgress,
                onDeleteClick = viewModel::showDeleteDeviceDialog
            )
        },
        snackbarHost = {
            SnackbarHost(snackbarHostState)
        },
        floatingActionButton = {
            if (pagerState.settledPage == 1) {
                FloatingActionButton(
                    onClick = {
                        val deviceId = uiState.deviceState.dataOrNull()?.id
                        if (deviceId != null) {
                            onNavigateToScheduleForm(deviceId, null)
                        }
                    }
                ) {
                    Icon(
                        imageVector = add,
                        contentDescription = "Add Schedule"
                    )
                }
            }
        }
    ) { innerPadding ->
        IotDeviceDetailContent(
            modifier = modifier.padding(innerPadding),
            onDeleteSchedule = viewModel::showDeleteScheduleDialog,
            pagerState = pagerState,
            state = uiState,
            shimmerProgress = shimmerProgress,
            onRefreshDevice = viewModel::refreshDevice,
            onRefreshSchedule = { viewModel.fetchRelaysSchedules(forceRefresh = true) },
            onNavigateToScheduleForm = { scheduleId ->
                val deviceId = uiState.deviceState.dataOrNull()?.id
                if (deviceId != null) {
                    onNavigateToScheduleForm(deviceId, scheduleId)
                }
            },
            onOpenRelay = viewModel.relayEditor::open,
            onToggleRelay = { relay, status ->
                viewModel.controlRelayStatus(relay = relay, status = status)
            },
            onEditSensorClick = viewModel::showEditSensorDialog
        )
    }
    val editor by viewModel.relayEditor.state.collectAsState()
    editor?.let { RelayDetailSheet(it, viewModel.relayEditor) }

    DialogDeleteSchedule(
        visible = uiState.showDeleteScheduleDialog,
        onDismissRequest = viewModel::dismissDeleteScheduleDialog,
        isDeleting = uiState.isDeletingItem,
        onConfirm = viewModel::submitDeleteSchedule
    )
    DialogDeleteDevice(
        visible = uiState.showDeleteDeviceDialog,
        isDeleting = uiState.isDeletingItem,
        onDismissRequest = viewModel::dismissDeleteDeviceDialog,
        onConfirm = viewModel::submitDeleteDevice
    )
    DialogEditSensorName(
        visible = uiState.showEditSensorDialog,
        isUpdating = uiState.isUpdatingItem,
        formField = uiState.sensorUpdateForm,
        onValueChange = viewModel::updateSensorNameFormField,
        onDismissRequest = viewModel::dismissEditSensorDialog,
        onConfirm = viewModel::submitEditSensor
    )
}

@Composable
internal fun IotDeviceDetailContent(
    modifier: Modifier = Modifier,
    state: IotDeviceDetailUiState,
    pagerState: PagerState,
    shimmerProgress: State<Float>,
    onRefreshSchedule: () -> Unit = {},
    onRefreshDevice: () -> Unit = {},
    onDeleteSchedule: (String) -> Unit = {},
    onNavigateToScheduleForm: (scheduleId: String) -> Unit = { },
    onOpenRelay: (IotRelay) -> Unit = {},
    onToggleRelay: (relay: String, status: Boolean) -> Unit = { _, _ -> },
    onEditSensorClick: (sensorId: String, sensorName: String) -> Unit = { _, _ -> }
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(color = MaterialTheme.colorScheme.surface)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        val scope = rememberCoroutineScope()
        SerakarsaSegmentedTab(
            tabs = tabs,
            icons = listOf(MaterialSymbolsToggleOn, MaterialSymbolsSchedule),
            selectedTabIndex = pagerState.currentPage,
            position = { pagerState.currentPage + pagerState.currentPageOffsetFraction },
            onTabSelected = { index ->
                scope.launch {
                    pagerState.animateScrollToPage(
                        index, animationSpec = tween(280, easing = FastOutSlowInEasing)
                    )
                }
            }
        )
        Spacer(Modifier.size(12.dp))
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.Top,
            pageSpacing = 16.dp
        ) { targetIndex ->
            when (targetIndex) {
                0 -> RefreshableDevicePage(
                    isRefreshing = state.deviceState.isRefreshing ||
                        state.sensorsState.isRefreshing || state.relaysState.isRefreshing,
                    onRefresh = onRefreshDevice
                ) {
                    IotDeviceDetailInformation(
                        sensorsUiState = state.sensorsState,
                        shimmerProgress = shimmerProgress,
                        onEditSensorClick = onEditSensorClick
                    )
                    Spacer(Modifier.size(8.dp))
                    IotRelayControl(
                        relaysUiState = state.relaysState,
                        shimmerProgress = shimmerProgress,
                        onOpenRelay = onOpenRelay,
                        onToggleRelay = onToggleRelay,
                        updatingRelays = state.updatingRelays
                    )
                }

                1 -> RefreshableDevicePage(
                    isRefreshing = state.schedulesState.isRefreshing,
                    onRefresh = onRefreshSchedule
                ) {
                    IotRelayScheduleControl(
                        schedulesUiState = state.schedulesState,
                        shimmerProgress = shimmerProgress,
                        onDeleteSchedule = onDeleteSchedule,
                        onNavigateToScheduleForm = onNavigateToScheduleForm
                    )
                }
            }
        }

    }
}

@Preview(showSystemUi = true)
@Composable
private fun IotDeviceDetailPreview() {
    SerakarsaTheme {
        val dummyState = createDeviceDetailUiState()
        val shimmerProgress = rememberShimmerProgress()
        Scaffold(
            topBar = {
                IotDeviceDetailTopBar(
                    onNavigateBack = {},
                    deviceUiState = dummyState.deviceState,
                    shimmerProgress = shimmerProgress
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = {}
                ) {
                    Icon(
                        imageVector = add,
                        contentDescription = "Add Schedule"
                    )
                }
            }
        ) { innerPadding ->
            IotDeviceDetailContent(
                modifier = Modifier.padding(innerPadding),
                state = dummyState,
                pagerState = rememberPagerState { tabs.size },
                shimmerProgress = shimmerProgress,
                onRefreshSchedule = { },
                onRefreshDevice = {},
                onDeleteSchedule = {},
            )
        }
    }
}

fun createDeviceDetailUiState(): IotDeviceDetailUiState {
    return IotDeviceDetailUiState(
        deviceState = UiResource.Success(data = DummyIoTDevices[0]),
        sensorsState = UiResource.Success(data = DummyIoTDeviceSensors),
        relaysState = UiResource.Success(data = DummyIotRelays),
        schedulesState = UiResource.Success(data = DummyIotRelaysSchedule)
    )
}
