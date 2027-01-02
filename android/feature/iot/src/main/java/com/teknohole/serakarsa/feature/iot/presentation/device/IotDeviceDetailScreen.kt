package com.teknohole.serakarsa.feature.iot.presentation.device

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.teknohole.serakarsa.core.common.result.UiResource
import com.teknohole.serakarsa.core.common.utils.dataOrNull
import com.teknohole.serakarsa.core.designsystem.R as CoreR
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaBackButton
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaDropdownMenu
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaDropdownMenuItem
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaSegmentedTab
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaShimmerPlaceholder
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaSnackBarVisuals
import com.teknohole.serakarsa.core.designsystem.components.SnackBarType
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsDelete
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsMoreVert
import com.teknohole.serakarsa.core.designsystem.icons.add
import com.teknohole.serakarsa.core.designsystem.theme.SerakarsaTheme
import com.teknohole.serakarsa.core.designsystem.utils.rememberShimmerProgress
import com.teknohole.serakarsa.core.domain.model.iot.DummyIoTDeviceSensors
import com.teknohole.serakarsa.core.domain.model.iot.DummyIoTDevices
import com.teknohole.serakarsa.core.domain.model.iot.DummyIotRelays
import com.teknohole.serakarsa.core.domain.model.iot.IotDevice
import com.teknohole.serakarsa.feature.iot.domain.model.DummyIotRelaysSchedule
import com.teknohole.serakarsa.feature.iot.presentation.device.components.DialogDeleteDevice
import com.teknohole.serakarsa.feature.iot.presentation.device.components.DialogDeleteSchedule
import com.teknohole.serakarsa.feature.iot.presentation.device.components.DialogEditSensorName
import com.teknohole.serakarsa.feature.iot.presentation.device.components.IotDeviceDetailInformation
import com.teknohole.serakarsa.feature.iot.presentation.device.components.IotRelayControl
import com.teknohole.serakarsa.feature.iot.presentation.device.components.IotRelayScheduleControl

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

    var selectedTab by rememberSaveable {
        mutableIntStateOf(0)
    }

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
            if (selectedTab == 1) {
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
            onSelectedTab = { index -> selectedTab = index },
            onDeleteSchedule = viewModel::showDeleteScheduleDialog,
            selectedTab = selectedTab,
            state = uiState,
            shimmerProgress = shimmerProgress,
            onRefreshRelay = { viewModel.fetchDeviceRelays(forceRefresh = true) },
            onRefreshSchedule = { viewModel.fetchRelaysSchedules(forceRefresh = true) },
            onNavigateToScheduleForm = { scheduleId ->
                val deviceId = uiState.deviceState.dataOrNull()?.id
                if (deviceId != null) {
                    onNavigateToScheduleForm(deviceId, scheduleId)
                }
            },
            onToggleRelay = { relay, status ->
                viewModel.controlRelayStatus(relay = relay, status = status)
            },
            onEditSensorClick = viewModel::showEditSensorDialog
        )
    }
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
private fun IotDeviceDetailContent(
    modifier: Modifier = Modifier,
    state: IotDeviceDetailUiState,
    selectedTab: Int,
    shimmerProgress: State<Float>,
    onRefreshSchedule: () -> Unit = {},
    onRefreshRelay: () -> Unit = {},
    onSelectedTab: (Int) -> Unit = {},
    onDeleteSchedule: (String) -> Unit = {},
    onNavigateToScheduleForm: (scheduleId: String) -> Unit = { },
    onToggleRelay: (relay: String, status: Boolean) -> Unit = { _, _ -> },
    onEditSensorClick: (sensorId: String, sensorName: String) -> Unit = { _, _ -> }
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(color = MaterialTheme.colorScheme.surface)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        IotDeviceDetailInformation(
            deviceUiState = state.deviceState,
            sensorsUiState = state.sensorsState,
            shimmerProgress = shimmerProgress,
            onEditSensorClick = onEditSensorClick
        )
        Spacer(Modifier.size(12.dp))
        SerakarsaSegmentedTab(
            tabs = tabs,
            selectedTabIndex = selectedTab,
            onTabSelected = { index -> onSelectedTab(index) }
        )

        Spacer(Modifier.size(6.dp))
        AnimatedContent(
            targetState = selectedTab,
            transitionSpec = {
                if (targetState > initialState) {
                    (slideInHorizontally(animationSpec = tween(300)) { width -> width } + fadeIn()).togetherWith(
                        slideOutHorizontally(animationSpec = tween(300)) { width -> -width } + fadeOut()
                    )
                } else {
                    (slideInHorizontally(animationSpec = tween(300)) { width -> -width } + fadeIn()).togetherWith(
                        slideOutHorizontally(animationSpec = tween(300)) { width -> width } + fadeOut()
                    )
                }
            },
            label = "tab_content_animation",
        ) { targetIndex ->
            when (targetIndex) {
                0 -> IotRelayControl(
                    relaysUiState = state.relaysState,
                    shimmerProgress = shimmerProgress,
                    onRelaysRefresh = onRefreshRelay,
                    onToggleRelay = onToggleRelay,
                    updatingRelays = state.updatingRelays
                )

                1 -> IotRelayScheduleControl(
                    schedulesUiState = state.schedulesState,
                    shimmerProgress = shimmerProgress,
                    onRelaysScheduleRefresh = onRefreshSchedule,
                    onDeleteSchedule = { scheduleId -> onDeleteSchedule(scheduleId) },
                    onNavigateToScheduleForm = { scheduleId -> onNavigateToScheduleForm(scheduleId) }
                )
            }
        }

    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IotDeviceDetailTopBar(
    modifier: Modifier = Modifier,
    onNavigateBack: () -> Unit = {},
    deviceUiState: UiResource<IotDevice>,
    shimmerProgress: State<Float>,
    onDeleteClick: () -> Unit = {}
) {
    var dropdownMenuExpanded by remember { mutableStateOf(false) }
    TopAppBar(
        modifier = modifier.dropShadow(
            shape = RectangleShape,
            shadow = Shadow(
                radius = 8.dp,
                offset = DpOffset(x = 0.dp, y = 1.dp),
                color = Color.Black,
                spread = 0.dp,
                alpha = 0.04f
            )
        ),
        title = {
            val device = deviceUiState.dataOrNull()
            if (device != null) {

                Column {
                    Text(device.name, style = MaterialTheme.typography.titleLarge)
                    Text(
                        device.model,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else if (deviceUiState is UiResource.Loading) {
                Column {
                    SerakarsaShimmerPlaceholder(
                        shimmerProgress,
                        modifier = Modifier
                            .height(12.dp)
                            .width(50.dp)
                    )
                    SerakarsaShimmerPlaceholder(
                        shimmerProgress,
                        modifier = Modifier
                            .height(12.dp)
                            .width(40.dp)
                    )
                }
            }
        },
        navigationIcon = {
            SerakarsaBackButton(
                onNavigateBack = onNavigateBack
            )
        },
        actions = {
            SerakarsaDropdownMenu(
                expanded = dropdownMenuExpanded,
                onDismissRequest = { dropdownMenuExpanded = false },
                anchor = {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .clickable {
                                dropdownMenuExpanded = true
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            MaterialSymbolsMoreVert,
                            contentDescription = stringResource(CoreR.string.core_cd_btn_more),
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                },

                ) {
                SerakarsaDropdownMenuItem(
                    text = "Hapus",
                    leadingIcon = MaterialSymbolsDelete,
                    onClick = {
                        dropdownMenuExpanded = false
                        onDeleteClick()
                    },
                    destructive = true
                )
            }
        }
    )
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
                selectedTab = 0,
                shimmerProgress = shimmerProgress,
                onRefreshSchedule = { },
                onRefreshRelay = {},
                onSelectedTab = {},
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
