package com.teknohole.serakarsa.feature.home.presentation.home

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaSnackBar
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaSnackBarVisuals
import com.teknohole.serakarsa.core.designsystem.components.SnackBarType
import com.teknohole.serakarsa.feature.home.presentation.home.components.HomeScreenAIChatFloatingActionButton
import com.teknohole.serakarsa.feature.home.presentation.home.components.HomeScreenTopBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    bottomBar: @Composable () -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel(),
    onNavigateToAiChat: (String) -> Unit,
    onNavigateToDetailIot: (String) -> Unit,
    onNavigateToNotifications: () -> Unit = {},
    unreadNotificationCount: Int = 0,
    deviceList: @Composable (Modifier, SnackbarHostState, (String) -> Unit) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let { errorText ->
            snackbarHostState.showSnackbar(
                SerakarsaSnackBarVisuals(message = errorText.asString(context), type = SnackBarType.ERROR)
            )
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is HomeUiEvent.NavigateToDetailIot -> onNavigateToDetailIot(event.deviceId)
            }
        }
    }

    Scaffold(
        bottomBar = bottomBar,
        topBar = {
            HomeScreenTopBar(
                unreadNotificationCount = unreadNotificationCount,
                onNotificationClick = onNavigateToNotifications
            )
        },
        floatingActionButton = {
            HomeScreenAIChatFloatingActionButton(
                onClick = {
                    state.profile?.id?.let(onNavigateToAiChat)
                }
            )
        },
        snackbarHost = {
            SnackbarHost(snackbarHostState) { SerakarsaSnackBar(it) }
        },
        modifier = modifier
    ) { innerPadding ->
        deviceList(Modifier.padding(innerPadding), snackbarHostState, viewModel::onIotDeviceClick)
    }
}
