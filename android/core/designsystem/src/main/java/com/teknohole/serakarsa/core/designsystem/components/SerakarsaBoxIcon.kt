package com.teknohole.serakarsa.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsAccountBalanceWallet
import com.teknohole.serakarsa.core.designsystem.theme.Dimensions
import com.teknohole.serakarsa.core.designsystem.theme.IconRole
import com.teknohole.serakarsa.core.designsystem.theme.SerakarsaTheme
import com.teknohole.serakarsa.core.designsystem.theme.iconColors

@Composable
fun SerakarsaBoxIcon(
    iconImageVector: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    iconScale: Float = 1f,
    role: IconRole = IconRole.Action,
    iconSize: Dp = Dimensions.menuIcon,
    containerSize: Dp = Dimensions.iconContainer,
    shape: Shape = MaterialTheme.shapes.medium
) {
    val colors = MaterialTheme.colorScheme.iconColors(role)
    Box(
        modifier = modifier
            .size(containerSize)
            .scale(iconScale)
            .background(colors.background, shape)
    ) {
        Icon(
            iconImageVector,
            contentDescription = contentDescription,
            modifier = Modifier
                .size(iconSize)
                .align(Alignment.Center),
            tint = colors.foreground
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
            role = IconRole.Action
        )
    }
}
