package com.teknohole.serakarsa.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsAccountBalanceWallet
import com.teknohole.serakarsa.core.designsystem.theme.SerakarsaTheme

@Composable
fun SerakarsaBoxIcon(
    iconImageVector: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    iconScale: Float = 1f,
    iconSize: Int = 40,
    boxInnerPadding: Int = 30,
    iconColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    backgroundColor: Color = Color.Transparent,
    useBorder: Boolean = true,
    borderColor: Color = MaterialTheme.colorScheme.outline.copy(alpha = 0.03f),
    borderWidth: Int = 2,
    shape: Shape = MaterialTheme.shapes.medium
) {
    Box(
        modifier = modifier
            .let { currentModifier ->
                if (useBorder)
                    currentModifier.border(
                        width = borderWidth.dp,
                        color = borderColor,
                        shape = shape,
                    ) else currentModifier
            }
            .background(color = backgroundColor, shape = shape)
            .size((iconSize + boxInnerPadding).dp)
            .scale(iconScale)
    ) {
        Icon(
            iconImageVector,
            contentDescription = contentDescription,
            modifier = Modifier
                .size(iconSize.dp)
                .align(Alignment.Center),
            tint = iconColor
        )
    }
}


@Preview(showBackground = true)
@Composable
private fun SerakarsaBoxIconPreview() {
    SerakarsaTheme {
        SerakarsaBoxIcon(
            iconImageVector = MaterialSymbolsAccountBalanceWallet,
            contentDescription = "Testing",
            backgroundColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.1f),
            useBorder = true
        )
    }
}