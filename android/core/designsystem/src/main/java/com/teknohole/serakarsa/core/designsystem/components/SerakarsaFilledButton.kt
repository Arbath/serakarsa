package com.teknohole.serakarsa.core.designsystem.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
fun SerakarsaFilledButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    text: String,
    prefixIcon: ImageVector? = null,
    suffixIcon: ImageVector? = null,
    isLoading: Boolean = false,
    filledWidth: Boolean = true,
    cornerSize: Dp = Dimensions.buttonRadius,
    horizontalPadding: Dp = Dimensions.contentPadding,
    verticalPadding: Dp = Dimensions.cardGap,
    colors: ButtonColors = ButtonDefaults.buttonColors(
        containerColor = MaterialTheme.colorScheme.primary
    ),
    textStyle: TextStyle = MaterialTheme.typography.labelLarge
) {
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = Dimensions.touchTarget).let { currentModifier ->
            if (filledWidth)
                currentModifier.fillMaxWidth()
            else currentModifier
        },
        enabled = enabled && !isLoading,
        shape = RoundedCornerShape(cornerSize),
        contentPadding = PaddingValues(horizontal = horizontalPadding, vertical = verticalPadding),
        colors = colors,
    ) {
        AnimatedContent(
            targetState = isLoading,
            transitionSpec = {
                fadeIn(animationSpec = tween(300)) togetherWith fadeOut(animationSpec = tween(300))
            },
            label = "button_loading_anim"
        ) { targetIsLoading ->
            if (targetIsLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Dimensions.itemGap)
                ) {
                    if (prefixIcon != null) Icon(
                        imageVector = prefixIcon,
                        contentDescription = null
                    )

                    Text(
                        text = text,
                        style = textStyle,
                        modifier = Modifier.weight(1f, fill = false)
                    )

                    if (suffixIcon != null) Icon(
                        imageVector = suffixIcon,
                        contentDescription = null
                    )

                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewSerakarsaFilledButton() {
    SerakarsaTheme {
        SerakarsaFilledButton(
            onClick = { },
            enabled = true,
            text = "Testing",
            prefixIcon = MaterialSymbolsAddCircle
//            isLoading = true
        )
    }
}