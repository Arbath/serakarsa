package com.teknohole.serakarsa.feature.home.presentation.home.components

import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.teknohole.serakarsa.core.designsystem.R
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaTopBar
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsNotifications

@Composable
fun HomeScreenTopBar(
    modifier: Modifier = Modifier,
    unreadNotificationCount: Int = 0,
    onNotificationClick: () -> Unit = {}
) {
    SerakarsaTopBar(
        title = stringResource(R.string.core_app_name_short),
        actionContentDescription = stringResource(R.string.core_cd_notifications),
        modifier = modifier,
        onActionClick = onNotificationClick,
        actionContent = {
            BadgedBox(
                badge = {
                    if (unreadNotificationCount > 0) {
                        Badge {
                            Text(
                                text = if (unreadNotificationCount > 99) "99+"
                                else unreadNotificationCount.toString()
                            )
                        }
                    }
                }
            ) {
                Icon(
                    imageVector = MaterialSymbolsNotifications,
                    contentDescription = null
                )
            }
        }
    )
}
