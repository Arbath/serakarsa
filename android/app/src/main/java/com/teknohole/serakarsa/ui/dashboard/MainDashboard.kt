package com.teknohole.serakarsa.ui.dashboard

import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsHome
import com.teknohole.serakarsa.core.designsystem.icons.person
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
    val navItemColors = myNavigationSuiteItemColors()
    NavigationSuiteScaffold(
        navigationSuiteItems = {
            AppDestination.entries.forEach {
                item(
                    icon = {
                        Icon(
                            imageVector = it.icon,
                            contentDescription = it.label
                        )
                    },
                    label = { Text(it.label, style = MaterialTheme.typography.labelSmall) },
                    selected = it == currentDestination,
                    onClick = { currentDestination = it },
                    colors = navItemColors,
                )
            }
        },
        modifier = Modifier.shadow(elevation = 2.dp)
    ) {
        when (currentDestination) {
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

enum class AppDestination(
    val label: String,
    val icon: ImageVector
) {
    HOME("Beranda", MaterialSymbolsHome),
    ACCOUNT("Akun", person)
}

@Composable
fun myNavigationSuiteItemColors() = NavigationSuiteDefaults.itemColors(
    navigationBarItemColors = NavigationBarItemDefaults.colors(
        selectedIconColor = MaterialTheme.colorScheme.primaryContainer,
        unselectedIconColor = MaterialTheme.colorScheme.onSurface,
        selectedTextColor = MaterialTheme.colorScheme.primaryContainer,
        unselectedTextColor = MaterialTheme.colorScheme.onSurface,
        indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f)
    ),
    navigationRailItemColors = NavigationRailItemDefaults.colors(
        selectedIconColor = MaterialTheme.colorScheme.primaryContainer,
        unselectedIconColor = MaterialTheme.colorScheme.onSurface,
        selectedTextColor = MaterialTheme.colorScheme.primaryContainer,
        unselectedTextColor = MaterialTheme.colorScheme.onSurface,
        indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f)
    ),
    navigationDrawerItemColors = NavigationDrawerItemDefaults.colors(
        selectedIconColor = MaterialTheme.colorScheme.primaryContainer,
        unselectedIconColor = MaterialTheme.colorScheme.onSurface,
        selectedTextColor = MaterialTheme.colorScheme.primaryContainer,
        unselectedTextColor = MaterialTheme.colorScheme.onSurface,
        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f)
    ),
)
