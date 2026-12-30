package com.teknohole.feature.home.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.teknohole.core.domain.model.DummyUser
import com.teknohole.core.domain.model.iot.DummyIoTDevices
import com.teknohole.designsystem.theme.MyTeknoholeTheme
import com.teknohole.feature.home.presentation.home.components.HomeScreenAIChatFloatingActionButton
import com.teknohole.feature.home.presentation.home.components.HomeScreenCreditComponent
import com.teknohole.feature.home.presentation.home.components.HomeScreenIotItem
import com.teknohole.feature.home.presentation.home.components.HomeScreenProfileWelcome
import com.teknohole.feature.home.presentation.home.components.HomeScreenServices
import com.teknohole.feature.home.presentation.home.components.HomeScreenTopBar
import com.teknohole.feature.home.presentation.home.components.skeleton.HomeScreenSkeleton
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
    onNavigateToAiChat: (String) -> Unit,
    onNavigateToIot: () -> Unit,
    onNavigateToDetailIot: (String) -> Unit,
    onNavigateToNotifications: () -> Unit = {},
    unreadNotificationCount: Int = 0
) {
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let { errorText ->
            snackbarHostState.showSnackbar(errorText.asString(context))
        }
    }

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is HomeUiEvent.NavigateToIotDashboard -> onNavigateToIot()
                is HomeUiEvent.NavigateToDetailIot -> onNavigateToDetailIot(event.deviceId)
            }
        }
    }

    Scaffold(
        topBar = {
            HomeScreenTopBar(
                unreadNotificationCount = unreadNotificationCount,
                onNotificationClick = onNavigateToNotifications
            )
        },
        floatingActionButton = {
            HomeScreenAIChatFloatingActionButton(
                onClick = {
                    if (state.profile != null)
                        onNavigateToAiChat(state.profile!!.id)
                }
            )
        },
        snackbarHost = {
            SnackbarHost(snackbarHostState)
        },
        modifier = modifier
    ) { innerPadding ->
        if (state.isLoading && state.profile == null && state.iotDevices.isEmpty()) {
            HomeScreenSkeleton(
                modifier = Modifier.padding(innerPadding)
            )
        } else {
            PullToRefreshBox(
                isRefreshing = state.isRefreshing,
                onRefresh = viewModel::refreshHomeData,
                modifier = Modifier.padding(innerPadding)
            ) {
                HomeScreenContent(
                    state = state,
                    onNavigateToIot = viewModel::onIotServiceClick,
                    onToggleCreditVisibility = viewModel::toggleCreditVisibility,
                    onSelectService = viewModel::selectService,
                    onNavigateToDetailIot = viewModel::onIotDeviceClick,
                    modifier = Modifier
                )
            }
        }
    }
}

@Composable
fun HomeScreenContent(
    state: HomeUiState,
    modifier: Modifier = Modifier,
    onNavigateToIot: () -> Unit = {},
    onNavigateToDetailIot: (String) -> Unit = {},
    onToggleCreditVisibility: () -> Unit = {},
    onSelectService: (MyTeknoholeServices) -> Unit = {},
) {
    val scrollState = rememberScrollState()
    val numberFormat = remember { NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID")) }

    val fullName = listOfNotNull(state.profile?.firstName, state.profile?.lastName)
        .joinToString(" ")
        .ifBlank { "User" }

    Column(
        modifier = modifier
            .background(
                color = MaterialTheme.colorScheme.background
            )
            .fillMaxSize()
            .padding(
                top = 8.dp,
                bottom = 0.dp,
                start = 16.dp,
                end = 16.dp
            )
            .verticalScroll(
                scrollState
            ),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        HomeScreenProfileWelcome(
            fullName = fullName,
            email = state.profile?.email.orEmpty(),
            profilePicture = state.profile?.profilePicture
        )

        HomeScreenCreditComponent(
            numberFormat = numberFormat,
            state = state,
            onToggleCreditVisibility = onToggleCreditVisibility
        )

        HomeScreenServices(
            isLoadingCheckIotService = state.isLoadingCheckIotService,
            onNavigateToIot = onNavigateToIot,
            onSelectService = onSelectService
        )

        val primaryDevice = state.iotDevices.firstOrNull()
        HomeScreenIotItem(
            deviceItem = primaryDevice,
            onManageClick = {if (primaryDevice != null) onNavigateToDetailIot(primaryDevice.device.id)}
        )

        Spacer(Modifier.size(22.dp))
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun HomeScreenPreview() {
    MyTeknoholeTheme {
        Scaffold(
            topBar = {
                HomeScreenTopBar()
            },
            floatingActionButton = {
                HomeScreenAIChatFloatingActionButton()
            }
        ) { innerPadding ->
            HomeScreenContent(
                state = HomeUiState(
                    profile = DummyUser,
                    iotDevices = listOf(HomeIotDeviceUiItem(device = DummyIoTDevices.first()))
                ),
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun HomeScreenPreviewDark() {
    MyTeknoholeTheme(darkTheme = true) {
        Scaffold(
            topBar = {
                HomeScreenTopBar()
            },
            floatingActionButton = {
                HomeScreenAIChatFloatingActionButton()
            }
        ) { innerPadding ->
            HomeScreenContent(
                state = HomeUiState(
                    profile = DummyUser,
                    iotDevices = listOf(HomeIotDeviceUiItem(device = DummyIoTDevices.first()))
                ),
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun HomeScreenLoadingPreview() {
    MyTeknoholeTheme {
        Scaffold(
            topBar = {
                HomeScreenTopBar()
            },
            floatingActionButton = {
                HomeScreenAIChatFloatingActionButton()
            }
        ) { innerPadding ->
            HomeScreenSkeleton(
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}
