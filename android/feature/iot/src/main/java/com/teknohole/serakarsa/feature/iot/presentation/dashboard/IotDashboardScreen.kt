package com.teknohole.serakarsa.feature.iot.presentation.dashboard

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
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
import com.teknohole.serakarsa.core.common.result.UiResource
import com.teknohole.serakarsa.core.designsystem.R as CoreR
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaBoxIcon
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaCard
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaSnackBar
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaSnackBarVisuals
import com.teknohole.serakarsa.core.designsystem.components.SnackBarType
import com.teknohole.serakarsa.core.designsystem.icons.FluentuiSystemIconsIot
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsKeyboardArrowDown
import com.teknohole.serakarsa.core.designsystem.theme.SerakarsaTheme
import com.teknohole.serakarsa.core.designsystem.utils.asString
import com.teknohole.serakarsa.core.domain.model.iot.DummyIoTDeviceSensors
import com.teknohole.serakarsa.core.domain.model.iot.DummyIoTDevices
import com.teknohole.serakarsa.core.domain.model.iot.IotDevice
import com.teknohole.serakarsa.feature.iot.presentation.dashboard.components.DialogEditDeviceName
import com.teknohole.serakarsa.feature.iot.presentation.dashboard.components.IotDashboardTopBar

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

    Scaffold(
        topBar = { IotDashboardTopBar(onNavigateBack = onNavigateBack) },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { snackBarData ->
                SerakarsaSnackBar(snackBarData = snackBarData)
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
        SerakarsaCard(
            onClick = { isExpanded = !isExpanded }
        ) {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SerakarsaBoxIcon(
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

        IotDeviceSection(
            onNavigateToDetail = onNavigateToDetail,
            onRefresh = onRefresh,
            onEditDeviceName = onEditDeviceName
        )
    }
}


@Preview(showSystemUi = true)
@Composable
private fun IotDashboardPreviewLight() {
    SerakarsaTheme {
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
