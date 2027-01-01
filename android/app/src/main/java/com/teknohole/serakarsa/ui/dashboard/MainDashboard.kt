package com.teknohole.serakarsa.ui.dashboard

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsHome
import com.teknohole.serakarsa.core.designsystem.icons.person
import com.teknohole.serakarsa.core.designsystem.theme.SerakarsaTheme
import com.teknohole.serakarsa.feature.account.presentation.account.AccountScreen
import com.teknohole.serakarsa.feature.home.presentation.home.HomeScreen
import com.teknohole.serakarsa.feature.iot.presentation.dashboard.IotDashboardViewModel
import com.teknohole.serakarsa.feature.iot.presentation.dashboard.IotDeviceList

@Composable
fun MainDashboardScreen(
    onNavigateToAiChat: (userId: String) -> Unit,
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
    val content: @Composable (@Composable () -> Unit) -> Unit = { bottomBar ->
        when (currentDestination) {
            AppDestination.HOME -> HomeScreen(
                bottomBar = bottomBar,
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
                bottomBar = bottomBar,
                onEditProfileClick = onNavigateToEditProfile,
                onNavigateToResetPassword = onNavigateToResetPassword,
                onLogoutSuccess = onLogout,
                onNotificationClick = onNavigateToNotifications,
                unreadNotificationCount = unreadNotificationCount,
                currentDeviceId = currentDeviceId
            )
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
            ) { content {} }
        } else {
            content {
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
                            .heightIn(min = 48.dp)
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                    ) {
                        Icon(destination.icon, contentDescription = null, tint = foreground)
                        Text(
                            text = destination.label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = foreground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun FloatingNavigationPreview() {
    SerakarsaTheme {
        FloatingNavigationBar(AppDestination.HOME) {}
    }
}
