package com.teknohole.serakarsa.core.designsystem.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsAddCircle
import com.teknohole.serakarsa.core.designsystem.theme.Dimensions
import com.teknohole.serakarsa.core.designsystem.theme.SerakarsaTheme

@Composable
fun SerakarsaOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    text: String,
    prefixIcon: ImageVector? = null,
    suffixIcon: ImageVector? = null,
    iconSize: Dp = 24.dp,
    isLoading: Boolean = false,
    textStyle: TextStyle = MaterialTheme.typography.labelLarge,
    colors: ButtonColors = ButtonDefaults.outlinedButtonColors(
        contentColor = MaterialTheme.colorScheme.primary,
    ),
    border: BorderStroke = BorderStroke(
        width = 1.dp,
        color = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(
            alpha = 0.2f
        )
    ),
    horizontalPadding: Dp = Dimensions.contentPadding,
    verticalPadding: Dp = Dimensions.cardGap,
) {
    OutlinedButton(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        colors = colors,
        border = border,
        enabled = enabled && !isLoading,
        contentPadding = PaddingValues(horizontal = horizontalPadding, vertical = verticalPadding),
        modifier = modifier.heightIn(min = Dimensions.touchTarget)
    ) {
        AnimatedContent(
            targetState = isLoading,
            transitionSpec = {
                fadeIn(animationSpec = tween(300)) togetherWith fadeOut(animationSpec = tween(300))
            },
            label = "outline_button_loading_anim"
        ) { targetIsLoading ->
            if (targetIsLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Dimensions.itemGap)
                ) {
                    if (prefixIcon != null) Icon(
                        imageVector = prefixIcon,
                        contentDescription = null,
                        Modifier.size(iconSize)
                    )

                    Text(
                        text = text,
                        style = textStyle,
                        modifier = Modifier.weight(1f, fill = false)
                    )

                    if (suffixIcon != null) Icon(
                        imageVector = suffixIcon,
                        contentDescription = null,
                        Modifier.size(iconSize)
                    )

                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewSerakarsaOutlinedButton() {
    SerakarsaTheme {
        SerakarsaOutlinedButton(
            onClick = { },
            enabled = true,
            text = "Testing",
            prefixIcon = MaterialSymbolsAddCircle,
        )
    }
}