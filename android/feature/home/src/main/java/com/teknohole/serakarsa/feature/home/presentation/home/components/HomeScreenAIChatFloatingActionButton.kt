package com.teknohole.serakarsa.feature.home.presentation.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.teknohole.serakarsa.core.designsystem.icons.LucideBotMessageSquare
import com.teknohole.serakarsa.feature.home.R

@Composable
fun HomeScreenAIChatFloatingActionButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val primaryContainerColor = MaterialTheme.colorScheme.primaryContainer
    ExtendedFloatingActionButton(
        onClick = onClick,
        contentColor = MaterialTheme.colorScheme.surfaceContainerHighest,
        containerColor = Color.Transparent,
        elevation = FloatingActionButtonDefaults.elevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp,
            focusedElevation = 0.dp,
            hoveredElevation = 0.dp
        ),
        modifier = modifier
            .dropShadow(
                shape = CircleShape,
                shadow = Shadow(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    alpha = 0.2f,
                    offset = DpOffset(x = 0.dp, y = 0.dp),
                    spread = 2.dp,
                    radius = 0.dp
                )
            )
            .clip(CircleShape)
            .drawWithCache {
                val componentWidth = size.width
                val componentHeight = size.height

                val dynamicGradient = Brush.linearGradient(
                    colors = listOf(
                        primaryColor,
                        primaryContainerColor
                    ),
                    start = Offset(x = 0f, y = componentHeight / 2f),
                    end = Offset(x = componentWidth, y = componentHeight / 2f)
                )
                onDrawBehind {
                    drawRect(brush = dynamicGradient)
                }
            },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = LucideBotMessageSquare,
                contentDescription = stringResource(R.string.home_fab_ai_cd),
                modifier = Modifier.size(19.dp)
            )
            Column {
                Text(
                    stringResource(R.string.home_fab_ai_title),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    stringResource(R.string.home_fab_ai_subtitle),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(
                            alpha = 0.9f
                        )
                    )
                )
            }
        }
    }
}