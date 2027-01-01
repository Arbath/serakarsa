package com.teknohole.serakarsa.feature.account.presentation.account.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaBoxIcon
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaCard
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsDelete
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsLogout
import com.teknohole.serakarsa.feature.account.R

@Composable
fun AccountLogoutCard(
    isLoggingOut: Boolean,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = MaterialTheme.colorScheme.tertiaryContainer
    val accentText = MaterialTheme.colorScheme.tertiary

    SerakarsaCard(
        modifier = modifier,
        padding = PaddingValues(0.dp),
        shape = MaterialTheme.shapes.large
    ) {
        AccountMenuRow(
            icon = MaterialSymbolsLogout,
            iconTint = accentText,
            iconBackground = accent.copy(alpha = 0.18f),
            title = stringResource(R.string.account_logout_title),
            subtitle = stringResource(R.string.account_logout_subtitle),
            titleColor = accentText,
            onClick = onLogoutClick,
            trailing = {
                if (isLoggingOut) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = accentText
                    )
                } else {
                    AccountChevron(tint = accentText)
                }
            }
        )
    }
}

@Composable
fun AccountDeleteAccountCard(
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val danger = MaterialTheme.colorScheme.error
    val dangerContainer = MaterialTheme.colorScheme.errorContainer
    val shape = MaterialTheme.shapes.large

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(dangerContainer.copy(alpha = 0.35f))
            .border(
                width = 1.dp,
                color = danger.copy(alpha = 0.10f),
                shape = shape
            )
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SerakarsaBoxIcon(
                iconImageVector = MaterialSymbolsDelete,
                contentDescription = null,
                iconSize = 22,
                boxInnerPadding = 22,
                iconColor = danger,
                backgroundColor = dangerContainer,
                borderWidth = 1,
                borderColor = danger.copy(alpha = 0.12f),
                shape = shape
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = stringResource(R.string.account_delete_title),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = danger,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(R.string.account_delete_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(
                        width = 1.dp,
                        color = danger.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(10.dp)
                    )
                    .clickable(onClick = onDeleteClick)
                    .padding(horizontal = 18.dp, vertical = 10.dp)
            ) {
                Text(
                    text = stringResource(R.string.account_delete_action),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = danger
                )
            }
        }
    }
}
