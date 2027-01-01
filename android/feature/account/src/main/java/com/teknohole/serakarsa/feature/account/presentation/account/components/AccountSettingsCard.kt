package com.teknohole.serakarsa.feature.account.presentation.account.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaCard
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaChip
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsLockReset
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsDeviceThermostat
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsManageAccounts
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsNotifications
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsSchedule
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsVerifiedUser
import com.teknohole.serakarsa.feature.account.R

@Composable
fun AccountSettingsCard(
    isNotificationEnabled: Boolean,
    isCriticalTemperatureNotificationEnabled: Boolean,
    isRelayScheduleNotificationEnabled: Boolean,
    onEditProfileClick: () -> Unit,
    onResetPasswordClick: () -> Unit,
    onNotificationToggle: (Boolean) -> Unit,
    onCriticalTemperatureToggle: (Boolean) -> Unit,
    onRelayScheduleToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primaryContainer
    val softPrimary = primary.copy(alpha = 0.10f)

    SerakarsaCard(
        modifier = modifier,
        padding = PaddingValues(0.dp),
        shape = MaterialTheme.shapes.large
    ) {
        Column {
            AccountMenuRow(
                icon = MaterialSymbolsManageAccounts,
                iconTint = primary,
                iconBackground = softPrimary,
                title = stringResource(R.string.account_edit_profile_title),
                subtitle = stringResource(R.string.account_edit_profile_subtitle),
                onClick = onEditProfileClick,
                trailing = { AccountChevron() }
            )
            AccountMenuRow(
                icon = MaterialSymbolsLockReset,
                iconTint = primary,
                iconBackground = softPrimary,
                title = stringResource(R.string.account_reset_password_title),
                subtitle = stringResource(R.string.account_reset_password_subtitle),
                onClick = onResetPasswordClick,
                trailing = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        SerakarsaChip(
                            text = stringResource(R.string.account_reset_password_badge),
                            surfaceColor = primary.copy(alpha = 0.12f),
                            onSurfaceColor = primary,
                            prefixIcon = {
                                Icon(
                                    imageVector = MaterialSymbolsVerifiedUser,
                                    contentDescription = null,
                                    modifier = Modifier.size(12.dp),
                                    tint = primary
                                )
                            }
                        )
                        AccountChevron()
                    }
                }
            )
            AccountMenuRow(
                icon = MaterialSymbolsNotifications,
                iconTint = primary,
                iconBackground = softPrimary,
                title = stringResource(R.string.account_notification_title),
                subtitle = stringResource(R.string.account_notification_subtitle),
                onClick = { onNotificationToggle(!isNotificationEnabled) },
                trailing = {
                    AccountSwitch(
                        checked = isNotificationEnabled,
                        onCheckedChange = onNotificationToggle
                    )
                }
            )
            AccountNotificationToggleRow(
                icon = MaterialSymbolsDeviceThermostat,
                iconTint = MaterialTheme.colorScheme.tertiaryContainer,
                title = stringResource(R.string.account_notification_critical_temperature),
                checked = isCriticalTemperatureNotificationEnabled,
                onCheckedChange = onCriticalTemperatureToggle
            )
            AccountNotificationToggleRow(
                icon = MaterialSymbolsSchedule,
                iconTint = primary,
                title = stringResource(R.string.account_notification_relay_schedule),
                checked = isRelayScheduleNotificationEnabled,
                onCheckedChange = onRelayScheduleToggle,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }
    }
}
