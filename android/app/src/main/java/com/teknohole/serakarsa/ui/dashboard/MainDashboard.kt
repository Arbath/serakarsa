package com.teknohole.serakarsa.ui.dashboard

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsHome
import com.teknohole.serakarsa.core.designsystem.icons.person
import com.teknohole.serakarsa.core.designsystem.theme.Dimensions
import com.teknohole.serakarsa.core.designsystem.theme.SerakarsaTheme
import com.teknohole.serakarsa.feature.account.presentation.account.AccountScreen
import com.teknohole.serakarsa.feature.home.presentation.home.HomeScreen
import com.teknohole.serakarsa.feature.iot.presentation.dashboard.IotDashboardViewModel
import com.teknohole.serakarsa.feature.iot.presentation.dashboard.IotDeviceList

@Composable
fun MainDashboardScreen(
    onNavigateToAiChat: () -> Unit,
    devicesViewModel: IotDashboardViewModel,
    onNavigateToDetailIot: (String) -> Unit = {},
    onNavigateToEditProfile: () -> Unit = {},
    onNavigateToResetPassword: (String) -> Unit = {},
    onNavigateToNotifications: () -> Unit = {},
    unreadNotificationCount: Int = 0,
    currentDeviceId: String? = null,
    onLogout: () -> Unit = {}
) {
    var currentDestination by rememberSaveable { mutableStateOf(AppDestination.HOME) }
    val tabState = rememberSaveableStateHolder()
    val content: @Composable () -> Unit = {
        AnimatedContent(
            targetState = currentDestination,
            modifier = Modifier.fillMaxSize(),
            transitionSpec = {
                val direction = if (targetState.ordinal > initialState.ordinal) 1 else -1
                val enter = slideInHorizontally(tween(280)) { direction * it / 6 } +
                    fadeIn(tween(200, delayMillis = 60))
                val exit = slideOutHorizontally(tween(220)) { -direction * it / 6 } +
                    fadeOut(tween(140))
                enter togetherWith exit
            },
            label = "Dashboard tab"
        ) { destination ->
            tabState.SaveableStateProvider(destination) {
                when (destination) {
                    AppDestination.HOME -> HomeScreen(
                        onNavigateToAiChat = onNavigateToAiChat,
                        onNavigateToDetailIot = onNavigateToDetailIot,
                        onNavigateToNotifications = onNavigateToNotifications,
                        unreadNotificationCount = unreadNotificationCount
                    ) { modifier, snackbar, openDevice ->
                        devicesViewModel.IotDeviceList(
                            modifier = modifier,
                            snackbarHostState = snackbar,
                            onNavigateToDetail = openDevice
                        )
                    }

                    AppDestination.ACCOUNT -> AccountScreen(
                        onEditProfileClick = onNavigateToEditProfile,
                        onNavigateToResetPassword = onNavigateToResetPassword,
                        onLogoutSuccess = onLogout,
                        onNotificationClick = onNavigateToNotifications,
                        unreadNotificationCount = unreadNotificationCount,
                        currentDeviceId = currentDeviceId
                    )
                }
            }
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        if (maxWidth >= 600.dp) {
            NavigationSuiteScaffold(
                navigationSuiteItems = {
                    AppDestination.entries.forEach { destination ->
                        item(
                            icon = { Icon(destination.icon, contentDescription = null) },
                            label = { Text(destination.label) },
                            selected = currentDestination == destination,
                            onClick = { currentDestination = destination }
                        )
                    }
                }
            ) { content() }
        } else {
            Column(Modifier.fillMaxSize()) {
                Box(
                    Modifier.weight(1f).consumeWindowInsets(
                        WindowInsets.navigationBars.only(WindowInsetsSides.Bottom)
                    )
                ) { content() }
                FloatingNavigationBar(currentDestination) { currentDestination = it }
            }
        }
    }
}

enum class AppDestination(
    val label: String,
    val icon: ImageVector
) {
    HOME("Beranda", MaterialSymbolsHome),
    ACCOUNT("Akun", person)
}

@Composable
private fun FloatingNavigationBar(
    selected: AppDestination,
    onSelect: (AppDestination) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val stackLabels = LocalDensity.current.fontScale >= 1.3f
    Box(
        modifier = Modifier.fillMaxWidth().navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 340.dp).fillMaxWidth(),
            shape = CircleShape,
            color = colors.surfaceContainerLowest,
            border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.5f)),
            shadowElevation = 8.dp
        ) {
            Row(
                modifier = Modifier.selectableGroup().padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                AppDestination.entries.forEach { destination ->
                    val active = selected == destination
                    val background by animateColorAsState(
                        if (active) colors.primaryContainer else Color.Transparent,
                        label = "Tab background"
                    )
                    val foreground by animateColorAsState(
                        if (active) colors.surfaceContainerLowest else colors.onSurfaceVariant,
                        label = "Tab foreground"
                    )
                    Row(
                        modifier = Modifier.weight(1f).clip(CircleShape)
                            .background(background)
                            .selectable(
                                selected = active,
                                role = Role.Tab,
                                onClick = { onSelect(destination) }
                            )
                            .heightIn(min = Dimensions.touchTarget)
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                    ) {
                        if (stackLabels) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(destination.icon, contentDescription = null, tint = foreground)
                                TabLabel(destination.label, foreground)
                            }
                        } else {
                            Icon(destination.icon, contentDescription = null, tint = foreground)
                            TabLabel(destination.label, foreground)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TabLabel(label: String, color: Color) {
    Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        textAlign = TextAlign.Center,
        color = color
    )
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun FloatingNavigationPreview() {
    SerakarsaTheme {
        FloatingNavigationBar(AppDestination.HOME) {}
    }
}
