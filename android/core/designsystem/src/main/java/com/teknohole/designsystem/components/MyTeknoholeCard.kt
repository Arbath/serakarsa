package com.teknohole.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teknohole.designsystem.theme.MyTeknoholeTheme
import com.teknohole.designsystem.utils.myTeknoholeCardShadow

@Composable
fun MyTeknoholeCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    shape: Shape = MaterialTheme.shapes.medium,
    padding: PaddingValues = PaddingValues(16.dp),
    backgroundColor: Color = MaterialTheme.colorScheme.surface,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .myTeknoholeCardShadow()
            .clip(
                shape
            )
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f),
                shape = shape
            )
            .background(color = backgroundColor, shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        onClick = onClick
                    )
                } else {
                    Modifier
                }
            )
            .padding(
                padding
            )
    ) { content() }
}

@Preview(showBackground = true)
@Composable
private fun MyTeknoholeCardPreview() {
    MyTeknoholeTheme(
        darkTheme = false
    ) {
        Box(
            Modifier.padding(10.dp)
        ) {
            MyTeknoholeCard {
                Text("random ajah", color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MyTeknoholeCardPreviewDark() {
    MyTeknoholeTheme(
        darkTheme = true
    ) {
        Box(
            Modifier.padding(10.dp)
        ) {
            MyTeknoholeCard {
                Text("random ajah", color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}