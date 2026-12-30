package com.teknohole.feature.home.presentation.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.teknohole.designsystem.components.MyTeknoholeClickableText
import com.teknohole.designsystem.components.MyTeknoholeFilledButton
import com.teknohole.designsystem.icons.MaterialSymbolsAccountBalanceWallet
import com.teknohole.designsystem.icons.MaterialSymbolsAddCircle
import com.teknohole.designsystem.icons.MaterialSymbolsKeyboardArrowRight
import com.teknohole.designsystem.icons.visibility
import com.teknohole.designsystem.icons.visibility_off
import com.teknohole.designsystem.utils.myTeknoholeCardShadow
import com.teknohole.feature.home.R
import com.teknohole.feature.home.presentation.home.HomeUiState
import java.text.NumberFormat

@Composable
fun HomeScreenCreditComponent(
    numberFormat: NumberFormat,
    state: HomeUiState,
    modifier: Modifier = Modifier,
    onToggleCreditVisibility: () -> Unit = {}
) {
    val surfaceContainerColor = MaterialTheme.colorScheme.surfaceContainerLow
    val surfaceColor = MaterialTheme.colorScheme.surface

    Column(
        modifier = modifier
            .myTeknoholeCardShadow()
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f),
                shape = MaterialTheme.shapes.medium
            )
            .drawWithCache {
                val componentWidth = size.width
                val componentHeight = size.height

                val dynamicGradient = Brush.linearGradient(
                    colors = listOf(
                        surfaceColor,
                        surfaceContainerColor
                    ),
                    start = Offset(x = (componentWidth / 2f) - 30f, y = -150f),
                    end = Offset(x = (componentWidth / 2f) + 30f, y = componentHeight + 150f),
                )
                onDrawBehind {
                    drawRect(
                        brush = dynamicGradient,
                    )
                }
            }
            .clip(MaterialTheme.shapes.medium)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(
                                alpha = 0.1f
                            ),
                            shape = RoundedCornerShape(6.dp)
                        )
                        .padding(4.dp)
                ) {
                    Icon(
                        imageVector = MaterialSymbolsAccountBalanceWallet,
                        contentDescription = MaterialSymbolsAccountBalanceWallet.name,
                        tint = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(Modifier.size(8.dp))
                Text(
                    stringResource(R.string.home_label_credit),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            MyTeknoholeClickableText(
                text = stringResource(R.string.home_action_transaction_history),
                suffixIcon = {
                    Icon(
                        MaterialSymbolsKeyboardArrowRight,
                        MaterialSymbolsKeyboardArrowRight.name,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            )

        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    stringResource(R.string.home_label_current_credit),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val creditAmount = state.profile?.credit ?: 0
                    val creditText = if (state.isCreditVisible) {
                        stringResource(
                            R.string.home_format_currency_idr,
                            numberFormat.format(creditAmount)
                        )
                    } else {
                        "Rp •••••"
                    }
                    Text(
                        creditText,
                        modifier = Modifier.weight(1f, fill = false),
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    IconButton(
                        onClick = onToggleCreditVisibility,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = if (state.isCreditVisible) visibility else visibility_off,
                            contentDescription = "Toggle Credit Visibility",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            MyTeknoholeFilledButton(
                onClick = {},
                text = stringResource(R.string.home_action_top_up),
                prefixIcon = MaterialSymbolsAddCircle,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                ),
                filledWidth = false,
                cornerSize = 12.dp,
                horizontalPadding = 16.dp,
                verticalPadding = 10.dp,
                modifier = Modifier.dropShadow(
                    shape = RoundedCornerShape(12.dp),
                    shadow = Shadow(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        alpha = 0.22f,
                        offset = DpOffset(x = 0.dp, y = 2.dp),
                        spread = 0.dp,
                        radius = 8.dp
                    )
                )
            )
        }
    }
}
