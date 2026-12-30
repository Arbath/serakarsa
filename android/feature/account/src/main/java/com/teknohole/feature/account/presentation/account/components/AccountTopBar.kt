package com.teknohole.feature.account.presentation.account.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.teknohole.designsystem.R
import com.teknohole.designsystem.components.MyTeknoholeNotificationBell
import com.teknohole.designsystem.components.MyTeknoholeTopBar
import com.teknohole.feature.account.R as AccountR

@Composable
fun AccountTopBar(
    modifier: Modifier = Modifier,
    unreadNotificationCount: Int = 0,
    onNotificationClick: () -> Unit = {}
) {
    MyTeknoholeTopBar(
        title = stringResource(R.string.core_app_name_short),
        subtitle = stringResource(AccountR.string.account_top_bar_subtitle),
        actionContentDescription = stringResource(AccountR.string.account_cd_notifications),
        onActionClick = onNotificationClick,
        modifier = modifier,
        actionContent = {
            MyTeknoholeNotificationBell(unreadCount = unreadNotificationCount)
        }
    )
}
