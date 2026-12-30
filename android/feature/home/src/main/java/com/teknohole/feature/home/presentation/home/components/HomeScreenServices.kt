package com.teknohole.feature.home.presentation.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.teknohole.designsystem.components.MyTeknoholeBoxIcon
import com.teknohole.designsystem.components.MyTeknoholeCard
import com.teknohole.designsystem.components.MyTeknoholeChip
import com.teknohole.designsystem.components.MyTeknoholeClickableText
import com.teknohole.designsystem.icons.FluentuiSystemIconsIot
import com.teknohole.designsystem.icons.HeroiconsServer
import com.teknohole.designsystem.icons.MaterialIconsWeb
import com.teknohole.feature.home.R
import com.teknohole.feature.home.presentation.home.MyTeknoholeServices

@Composable
fun HomeScreenServices(
    modifier: Modifier = Modifier,
    isLoadingCheckIotService: Boolean = false,
    onNavigateToIot: () -> Unit = {},
    onSelectService: (MyTeknoholeServices) -> Unit = {}
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    stringResource(R.string.home_services_title),
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    stringResource(R.string.home_services_subtitle),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            MyTeknoholeClickableText(
                text = stringResource(R.string.home_action_see_all),
                onClick = {}
            )
        }

        FlowRow(
            maxItemsInEachRow = 2,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HomeScreenServiceItemCompose(
                title = stringResource(R.string.home_service_iot_title),
                description = stringResource(R.string.home_service_iot_desc),
                icon = FluentuiSystemIconsIot,
                chipText = if (isLoadingCheckIotService) "Memeriksa..." else stringResource(R.string.home_badge_main),
                iconColor = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.weight(1f),
                onClick = if (!isLoadingCheckIotService) {
                    {
                        onSelectService(MyTeknoholeServices.IOT)
                        onNavigateToIot()
                    }
                } else null
            )

            HomeScreenServiceItemCompose(
                title = stringResource(R.string.home_service_hosting_title),
                description = stringResource(R.string.home_service_hosting_desc),
                icon = HeroiconsServer,
                chipText = stringResource(R.string.home_badge_coming_soon),
                iconColor = MaterialTheme.colorScheme.primary,
                chipTextColor = MaterialTheme.colorScheme.onTertiaryContainer,
                chipBackgroundColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.3f),
                modifier = Modifier.weight(1f),
                onClick = { onSelectService(MyTeknoholeServices.HOSTING) }
            )
            HomeScreenServiceItemCompose(
                title = stringResource(R.string.home_service_dev_title),
                description = stringResource(R.string.home_service_dev_desc),
                icon = MaterialIconsWeb,
                chipText = stringResource(R.string.home_badge_coming_soon),
                iconColor = MaterialTheme.colorScheme.primary,
                chipTextColor = MaterialTheme.colorScheme.onTertiaryContainer,
                chipBackgroundColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.3f),
                modifier = Modifier.weight(1f),
                onClick = { onSelectService(MyTeknoholeServices.WEBSITE) }
            )
            Spacer(Modifier.weight(1f))
        }
    }
}

@Composable
private fun HomeScreenServiceItemCompose(
    modifier: Modifier = Modifier,
    title: String,
    description: String,
    icon: ImageVector,
    chipText: String,
    chipTextColor: Color = MaterialTheme.colorScheme.onSurface,
    chipBackgroundColor: Color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f),
    iconColor: Color,
    onClick: (() -> Unit)? = {}
) {
    MyTeknoholeCard(modifier, onClick = onClick) {
        Column(
            modifier = Modifier,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MyTeknoholeBoxIcon(
                    icon,
                    title,
                    useBorder = false,
                    backgroundColor = iconColor.copy(alpha = 0.1f),
                    iconSize = 20,
                    boxInnerPadding = 20,
                    iconColor = iconColor
                )
                MyTeknoholeChip(
                    text = chipText,
                    onSurfaceColor = chipTextColor,
                    surfaceColor = chipBackgroundColor
                )
            }
            Column {
                Text(
                    title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
