package com.teknohole.serakarsa.feature.account.presentation.account.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaCard
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaChip
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsSupportAgent
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsVerifiedUser
import com.teknohole.serakarsa.feature.account.R

@Composable
fun AccountSupportCard(
    versionText: String,
    onHelpCenterClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primaryContainer

    SerakarsaCard(
        modifier = modifier,
        padding = PaddingValues(0.dp),
        shape = MaterialTheme.shapes.large
    ) {
        Column {
            AccountMenuRow(
                icon = MaterialSymbolsSupportAgent,
                iconTint = primary,
                iconBackground = primary.copy(alpha = 0.10f),
                title = stringResource(R.string.account_help_title),
                subtitle = stringResource(R.string.account_help_subtitle),
                onClick = onHelpCenterClick,
                trailing = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        SerakarsaChip(
                            text = stringResource(R.string.account_help_badge),
                            surfaceColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.16f),
                            onSurfaceColor = MaterialTheme.colorScheme.tertiary
                        )
                        AccountChevron()
                    }
                }
            )
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = MaterialSymbolsVerifiedUser,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = primary
                )
                Text(
                    text = versionText,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                SerakarsaChip(
                    text = stringResource(R.string.account_app_badge),
                    surfaceColor = primary.copy(alpha = 0.12f),
                    onSurfaceColor = primary
                )
            }
        }
    }
}
