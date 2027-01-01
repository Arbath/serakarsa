package com.teknohole.serakarsa.core.designsystem.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsKeyboardArrowRight
import com.teknohole.serakarsa.core.designsystem.theme.SerakarsaTheme

@Composable
fun SerakarsaClickableText(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
    color: Color = MaterialTheme.colorScheme.primary,
    style: TextStyle = MaterialTheme.typography.labelMedium,
    enabled: Boolean = true,
    suffixIcon: @Composable (() -> Unit)? = null,
    prefixIcon: @Composable (() -> Unit)? = null,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(
                RoundedCornerShape(8.dp)
            )
            .clickable(
                onClick = onClick,
                enabled = enabled
            )
            .padding(
                horizontal = 8.dp,
                vertical = 0.dp
            )
    ) {
        prefixIcon?.invoke()
        Text(
            text,
            style = style,
            color = color
        )
        suffixIcon?.invoke()
    }

}

@Preview(showBackground = true)
@Composable
private fun SerakarsaClickableTextPreview() {
    SerakarsaTheme {
        SerakarsaClickableText(text = "Preview", prefixIcon = {
            Icon(MaterialSymbolsKeyboardArrowRight, "testing")
        })
    }
}