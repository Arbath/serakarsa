package com.teknohole.feature.account.presentation.account

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.pm.PackageInfoCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.teknohole.core.domain.model.DummyUser
import com.teknohole.core.domain.repository.UserDevice
import com.teknohole.designsystem.theme.MyTeknoholeTheme
import com.teknohole.designsystem.utils.asString
import com.teknohole.feature.account.R
import com.teknohole.feature.account.presentation.account.components.AccountDeleteAccountCard
import com.teknohole.feature.account.presentation.account.components.AccountDeviceDeleteDialog
import com.teknohole.feature.account.presentation.account.components.AccountDevicesCard
import com.teknohole.feature.account.presentation.account.components.AccountDeleteAccountDialog
import com.teknohole.feature.account.presentation.account.components.AccountLogoutCard
import com.teknohole.feature.account.presentation.account.components.AccountProfileCard
import com.teknohole.feature.account.presentation.account.components.AccountSectionHeader
import com.teknohole.feature.account.presentation.account.components.AccountSettingsCard
import com.teknohole.feature.account.presentation.account.components.AccountSupportCard
import com.teknohole.feature.account.presentation.account.components.AccountTopBar
import kotlinx.coroutines.launch

@Composable
fun AccountScreen(
    modifier: Modifier = Modifier,
    viewModel: AccountViewModel = hiltViewModel(),
    onEditProfileClick: () -> Unit = {},
    onNavigateToResetPassword: (String) -> Unit = {},
    onLogoutSuccess: () -> Unit = {},
    onNotificationClick: () -> Unit = {},
    unreadNotificationCount: Int = 0,
    currentDeviceId: String? = null
) {
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val resources = LocalResources.current
    val scope = rememberCoroutineScope()
    var isDeleteDialogVisible by rememberSaveable { mutableStateOf(false) }
    var devicePendingDeletion by remember { mutableStateOf<UserDevice?>(null) }

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                AccountUiEvent.LogoutSuccess -> onLogoutSuccess()
                is AccountUiEvent.ShowMessage -> snackbarHostState.showSnackbar(
                    event.message.asString(context)
                )
            }
        }
    }

    fun showComingSoonMessage(titleResId: Int) {
        scope.launch {
            snackbarHostState.showSnackbar(
                resources.getString(
                    R.string.account_message_coming_soon,
                    resources.getString(titleResId)
                )
            )
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            AccountTopBar(
                unreadNotificationCount = unreadNotificationCount,
                onNotificationClick = onNotificationClick
            )
        },
        snackbarHost = {
            SnackbarHost(snackbarHostState)
        }
    ) { innerPadding ->
        AccountScreenContent(
            state = state,
            modifier = Modifier.padding(innerPadding),
            onEditProfileClick = onEditProfileClick,
            onResetPasswordClick = {
                onNavigateToResetPassword(state.profile?.email.orEmpty())
            },
            onPrivacySystemClick = {
                showComingSoonMessage(R.string.account_privacy_system)
            },
            onHelpCenterClick = {
                showComingSoonMessage(R.string.account_help_title)
            },
            onLogoutClick = viewModel::logout,
            onDeleteAccountClick = { isDeleteDialogVisible = true },
            onNotificationToggle = viewModel::toggleNotification,
            onCriticalTemperatureToggle = viewModel::toggleCriticalTemperatureNotification,
            onRelayScheduleToggle = viewModel::toggleRelayScheduleNotification,
            devices = state.devices,
            isLoadingDevices = state.isLoadingDevices,
            devicesErrorMessage = state.devicesErrorMessage?.asString(context),
            currentDeviceId = currentDeviceId,
            deletingDeviceId = state.deletingDeviceId,
            onDeleteDeviceClick = { devicePendingDeletion = it },
            onRetryDevicesClick = viewModel::loadDevices
        )
    }

    devicePendingDeletion?.let { device ->
        AccountDeviceDeleteDialog(
            deviceName = device.name.ifBlank { device.platform },
            onConfirm = {
                devicePendingDeletion = null
                viewModel.deleteDevice(device)
            },
            onDismiss = { devicePendingDeletion = null }
        )
    }

    AccountDeleteAccountDialog(
        visible = isDeleteDialogVisible,
        onDismissRequest = { isDeleteDialogVisible = false },
        onConfirm = {
            isDeleteDialogVisible = false
            scope.launch {
                snackbarHostState.showSnackbar(
                    resources.getString(R.string.account_delete_unavailable)
                )
            }
        }
    )
}

@Composable
fun AccountScreenContent(
    state: AccountUiState,
    modifier: Modifier = Modifier,
    versionText: String? = null,
    onEditProfileClick: () -> Unit = {},
    onResetPasswordClick: () -> Unit = {},
    onPrivacySystemClick: () -> Unit = {},
    onHelpCenterClick: () -> Unit = {},
    onLogoutClick: () -> Unit = {},
    onDeleteAccountClick: () -> Unit = {},
    onNotificationToggle: (Boolean) -> Unit = {},
    onCriticalTemperatureToggle: (Boolean) -> Unit = {},
    onRelayScheduleToggle: (Boolean) -> Unit = {},
    devices: List<UserDevice> = emptyList(),
    isLoadingDevices: Boolean = false,
    devicesErrorMessage: String? = null,
    currentDeviceId: String? = null,
    deletingDeviceId: String? = null,
    onDeleteDeviceClick: (UserDevice) -> Unit = {},
    onRetryDevicesClick: () -> Unit = {},
) {
    val scrollState = rememberScrollState()
    val resolvedVersionText = versionText ?: rememberAppVersionText()
    val fullName = listOfNotNull(state.profile?.firstName, state.profile?.lastName)
        .filter { it.isNotBlank() }
        .joinToString(" ")
        .ifBlank { "User" }

    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.background)
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        AccountProfileCard(
            fullName = fullName,
            email = state.profile?.email.orEmpty(),
            profilePicture = state.profile?.profilePicture,
            onEditClick = onEditProfileClick
        )

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            AccountSectionHeader(
                title = stringResource(R.string.account_section_account_settings),
                actionText = stringResource(R.string.account_privacy_system),
                onActionClick = onPrivacySystemClick
            )
            AccountSettingsCard(
                isNotificationEnabled = state.isNotificationEnabled,
                isCriticalTemperatureNotificationEnabled = state.isCriticalTemperatureNotificationEnabled,
                isRelayScheduleNotificationEnabled = state.isRelayScheduleNotificationEnabled,
                onEditProfileClick = onEditProfileClick,
                onResetPasswordClick = onResetPasswordClick,
                onNotificationToggle = onNotificationToggle,
                onCriticalTemperatureToggle = onCriticalTemperatureToggle,
                onRelayScheduleToggle = onRelayScheduleToggle
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            AccountSectionHeader(
                title = stringResource(R.string.account_section_devices)
            )
            AccountDevicesCard(
                devices = devices,
                isLoading = isLoadingDevices,
                errorMessage = devicesErrorMessage,
                currentDeviceId = currentDeviceId,
                deletingDeviceId = deletingDeviceId,
                onDeleteClick = onDeleteDeviceClick,
                onRetryClick = onRetryDevicesClick
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            AccountSectionHeader(
                title = stringResource(R.string.account_section_help)
            )
            AccountSupportCard(
                versionText = resolvedVersionText,
                onHelpCenterClick = onHelpCenterClick
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            AccountSectionHeader(
                title = stringResource(R.string.account_section_session)
            )
            AccountLogoutCard(
                isLoggingOut = state.isLoggingOut,
                onLogoutClick = onLogoutClick
            )
            AccountDeleteAccountCard(
                onDeleteClick = onDeleteAccountClick
            )
        }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun rememberAppVersionText(): String {
    val context = LocalContext.current
    val packageInfo = remember(context) {
        runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0)
        }.getOrNull()
    }

    return if (packageInfo != null) {
        stringResource(
            R.string.account_version_format,
            packageInfo.versionName ?: "-",
            PackageInfoCompat.getLongVersionCode(packageInfo)
        )
    } else {
        stringResource(R.string.account_version_unknown)
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun AccountScreenPreview() {
    MyTeknoholeTheme {
        Scaffold(
            topBar = { AccountTopBar() }
        ) { innerPadding ->
            AccountScreenContent(
                state = AccountUiState(profile = DummyUser),
                modifier = Modifier.padding(innerPadding),
                versionText = "Versi 1.0 (Build 1)"
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun AccountScreenPreviewDark() {
    MyTeknoholeTheme(darkTheme = true) {
        Scaffold(
            topBar = { AccountTopBar() }
        ) { innerPadding ->
            AccountScreenContent(
                state = AccountUiState(profile = DummyUser),
                modifier = Modifier.padding(innerPadding),
                versionText = "Versi 1.0 (Build 1)"
            )
        }
    }
}
