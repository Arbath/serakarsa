package com.teknohole.serakarsa.feature.account.presentation.account.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaCard
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaMenuRow
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaOutlinedButton
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsDelete
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsLogout
import com.teknohole.serakarsa.core.designsystem.theme.Dimensions
import com.teknohole.serakarsa.core.designsystem.theme.IconRole
import com.teknohole.serakarsa.feature.account.R

@Composable
fun AccountLogoutCard(
    isLoggingOut: Boolean,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accentText = MaterialTheme.colorScheme.error

    SerakarsaCard(
        modifier = modifier,
        padding = PaddingValues(0.dp),
        shape = MaterialTheme.shapes.large
    ) {
        SerakarsaMenuRow(
            icon = MaterialSymbolsLogout,
            role = IconRole.Danger,
            title = stringResource(R.string.account_logout_title),
            subtitle = stringResource(R.string.account_logout_subtitle),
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
    SerakarsaCard(modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(Dimensions.cardGap)) {
            SerakarsaMenuRow(
                icon = MaterialSymbolsDelete,
                title = stringResource(R.string.account_delete_title),
                subtitle = stringResource(R.string.account_delete_subtitle),
                role = IconRole.Danger,
                inset = false
            )
            SerakarsaOutlinedButton(
                text = stringResource(R.string.account_delete_action),
                onClick = onDeleteClick,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = danger),
                border = BorderStroke(1.dp, danger)
            )
        }
    }
}
