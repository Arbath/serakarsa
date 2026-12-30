package com.teknohole.feature.iot.presentation.schedule

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.teknohole.core.common.result.UiResource
import com.teknohole.core.common.state.FormField
import com.teknohole.core.common.utils.dataOrNull
import com.teknohole.core.domain.model.iot.DummyIotRelays
import com.teknohole.designsystem.components.MyTeknoholeBackButton
import com.teknohole.designsystem.components.MyTeknoholeFilledButton
import com.teknohole.designsystem.components.MyTeknoholeSnackBarVisuals
import com.teknohole.designsystem.components.MyTeknoholeTextField
import com.teknohole.designsystem.components.MyTeknoholeTimePicker
import com.teknohole.designsystem.components.SnackBarType
import com.teknohole.designsystem.components.dialog.MyTeknoholeDurationPickerDialog
import com.teknohole.designsystem.icons.MaterialSymbolsCheck
import com.teknohole.designsystem.icons.MaterialSymbolsSchedule
import com.teknohole.designsystem.theme.MyTeknoholeTheme
import com.teknohole.designsystem.utils.asString
import com.teknohole.designsystem.utils.rememberShimmerProgress
import com.teknohole.feature.iot.presentation.schedule.components.DayOfWeekListChipSelector
import com.teknohole.feature.iot.presentation.schedule.components.IotScheduleStatusToggle
import com.teknohole.feature.iot.presentation.schedule.components.IotSelectableRelayItem
import com.teknohole.feature.iot.presentation.schedule.components.skeleton.IotSelectableRelayItemSkeleton
import com.teknohole.feature.iot.presentation.utils.formatDurationText
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@Composable
fun IotRelayScheduleFormScreen(
    onNavigateBack: () -> Unit,
    onScheduleSaved: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: IotRelayScheduleFormViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { errorText ->
            snackbarHostState.showSnackbar(
                visuals = MyTeknoholeSnackBarVisuals(
                    message = errorText.asString(context),
                    type = SnackBarType.ERROR
                )
            )
        }
        viewModel.onSnackBarShown()
    }

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                IotRelayScheduleUiEvent.NavigateBack -> {
                    Log.d("ScheduleFlow", "1. NavigateBack event received")
                    onScheduleSaved()
                }
            }
        }
    }

    Scaffold(
        topBar = {
            IotRelayScheduleFormAppBar(
                onNavigateBack = onNavigateBack
            )
        },
        snackbarHost = {
            SnackbarHost(snackbarHostState)
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                modifier = modifier
                    .fillMaxWidth(),

                shadowElevation = 8.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    MyTeknoholeFilledButton(
                        text = "Simpan Jadwal",
                        onClick = viewModel::submitSchedule,
                        prefixIcon = MaterialSymbolsCheck,
                        isLoading = uiState.isSubmitting
                    )
                }
            }
        }
    ) { innerPadding ->
        IotRelayScheduleFormContent(
            modifier = Modifier.padding(innerPadding),
            uiState = uiState,
            onNameChange = viewModel::updateScheduleName,
            onTimeChange = viewModel::updateScheduleTime,
            onDurationChange = viewModel::updateScheduleDuration,
            onRepeatWeekdaysChange = viewModel::updateRepeatWeekdays,
            onToggleStatus = viewModel::updateScheduleStatus,
            onToggleRelay = viewModel::toggleRelay
        )
    }
}

@Composable
private fun IotRelayScheduleFormContent(
    modifier: Modifier = Modifier,
    uiState: IotRelayScheduleFormUiState,
    onNameChange: (String) -> Unit = {},
    onTimeChange: (LocalTime) -> Unit = {},
    onDurationChange: (String) -> Unit = {},
    onRepeatWeekdaysChange: (Set<DayOfWeek>) -> Unit = {},
    onToggleStatus: (Boolean) -> Unit = {},
    onToggleRelay: (String) -> Unit = {}
) {
    val shimmerProgress = rememberShimmerProgress()
    val focusManager = LocalFocusManager.current
    var showTimePicker by remember { mutableStateOf(false) }
    var showDurationPicker by remember { mutableStateOf(false) }

    val relayUiState = uiState.availableRelays
    val availableRelays = relayUiState.dataOrNull()
    LazyColumn(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {

            MyTeknoholeTextField(
                value = uiState.name.value,
                onValueChange = onNameChange,
                isError = uiState.name.isError,
                errorMessage = uiState.name.error?.asString(),
                label = "Nama",
                modifier = Modifier.fillMaxWidth(),
                maxLine = 1,
                singleLine = true,
                placeholder = "Masukkan nama jadwal",
                nextFocus = {
                    focusManager.moveFocus(FocusDirection.Next)
                },
            )
        }

        item {

            MyTeknoholeTextField(
                value = uiState.time.value?.format(
                    DateTimeFormatter.ofPattern("HH:mm")
                ) ?: "",
                onValueChange = {},
                label = "Waktu Mulai",
                isError = uiState.time.isError,
                errorMessage = uiState.time.error?.asString(),
                maxLine = 1,
                placeholder = "Pilih waktu",
                clickable = true,
                singleLine = true,
                onClick = { showTimePicker = true },
                readOnly = true,
                nextFocus = {
                    focusManager.moveFocus(FocusDirection.Next)
                },
                trailingIcon = {
                    Icon(
                        imageVector = MaterialSymbolsSchedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.outline
                    )
                }
            )
        }

        item {
            MyTeknoholeTextField(
                value = formatDurationText(uiState.duration.value.toLongOrNull() ?: 0L),
                onValueChange = {},
                isError = uiState.duration.isError,
                errorMessage = uiState.duration.error?.asString(),
                label = "Durasi Operasi",
                maxLine = 1,
                singleLine = true,
                placeholder = "Pilih durasi",
                clickable = true,
                readOnly = true,
                onClick = {
                    showDurationPicker = true
                }
            )
        }

        item {

            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val selectedDayCount = uiState.repeatWeekdays.value.size
                    Text("PENGULANGAN HARI", style = MaterialTheme.typography.labelLarge)
                    if (selectedDayCount > 0)
                        Text(
                            "$selectedDayCount Hari Terpilih",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                }
                DayOfWeekListChipSelector(
                    selectedDays = uiState.repeatWeekdays.value,
                    onSelectionChange = onRepeatWeekdaysChange
                )
            }
        }

        item {

            Column {
                Text(
                    "AKSI TARGET RELAY",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.size(6.dp))
                IotScheduleStatusToggle(
                    value = uiState.status,
                    onToggle = onToggleStatus
                )
            }
        }

        item {

            Column {
                Text(
                    "TARGET PERANGKAT RELAY",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    "Pilih target perangkat relay yang akan dieksekusi pada jadwal ini:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        when {
            availableRelays == null -> {
                when (relayUiState) {
                    is UiResource.Error -> {
                        item {

                            Text(
                                text = relayUiState.message.asString(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }

                    is UiResource.Loading -> {
                        item {

                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Spacer(Modifier.size(1.dp))
                                repeat(3) {
                                    IotSelectableRelayItemSkeleton(
                                        shimmerProgress = shimmerProgress
                                    )
                                }
                            }
                        }
                    }

                    is UiResource.Success -> Unit
                }
            }

            availableRelays.isEmpty() -> {
                item {

                    Text(
                        text = "Belum ada relay yang tersedia pada perangkat anda, tidak dapat membuat penjadwalan.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            else -> {
                items(items = availableRelays, key = { it.id }) { relay ->
                    IotSelectableRelayItem(
                        relay = relay,
                        isSelected = relay.relay in uiState.selectedRelays.value,
                        onRelaySelected = { relay -> onToggleRelay(relay.relay) }
                    )
                }
            }
        }
    }

    if (showTimePicker) {
        MyTeknoholeTimePicker(
            initialTime = uiState.time.value ?: LocalTime.now(),
            onTimeSelected = { selectedTime ->
                onTimeChange(selectedTime)
            },
            onDismiss = { showTimePicker = false }
        )
    }

    if (showDurationPicker) {
        MyTeknoholeDurationPickerDialog(
            initialDurationSeconds = uiState.duration.value.toLongOrNull() ?: 0L,
            maxHours = 24,
            onDismiss = {
                showTimePicker = false
            },
            onDurationSelected = { totalSeconds ->
                onDurationChange(totalSeconds.toString())
                showDurationPicker = false
            }
        )
    }

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun IotRelayScheduleFormAppBar(
    modifier: Modifier = Modifier,
    onNavigateBack: () -> Unit
) {
    TopAppBar(
        modifier = modifier,
        title = {
            Text(
                "Tambah Jadwal Relay",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        navigationIcon = {
            MyTeknoholeBackButton(
                onNavigateBack = onNavigateBack
            )
        },
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun IotRelayScheduleFormScreenPreview() {
    MyTeknoholeTheme {
        Scaffold(
            topBar = {
                IotRelayScheduleFormAppBar(
                    onNavigateBack = {}
                )
            },
            bottomBar = {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth(),

                    shadowElevation = 8.dp
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        MyTeknoholeFilledButton(
                            text = "Simpan Jadwal",
                            onClick = {},
                            prefixIcon = MaterialSymbolsCheck,
                            isLoading = false
                        )
                    }
                }
            }
        ) { innerPadding ->
            IotRelayScheduleFormContent(
                modifier = Modifier.padding(innerPadding),
                uiState = IotRelayScheduleFormUiState(
                    availableRelays = UiResource.Success(DummyIotRelays),
                    selectedRelays = FormField(value = setOf(DummyIotRelays[0].relay)),
                    repeatWeekdays = FormField(value = setOf(DayOfWeek.SUNDAY, DayOfWeek.MONDAY))
                )
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun IotRelayScheduleFormScreenDarkPreview() {
    MyTeknoholeTheme(darkTheme = true) {
        Scaffold(
            topBar = {
                IotRelayScheduleFormAppBar(
                    onNavigateBack = {}
                )
            }
        ) { innerPadding ->
            IotRelayScheduleFormContent(
                modifier = Modifier.padding(innerPadding),
                uiState = IotRelayScheduleFormUiState(
                    time = FormField(value = LocalTime.now()),
                    availableRelays = UiResource.Success(DummyIotRelays),
                    selectedRelays = FormField(value = setOf(DummyIotRelays[0].relay))
                )
            )
        }
    }
}