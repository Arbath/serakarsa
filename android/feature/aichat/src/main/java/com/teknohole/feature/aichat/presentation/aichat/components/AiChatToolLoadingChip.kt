package com.teknohole.feature.aichat.presentation.aichat.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teknohole.designsystem.theme.MyTeknoholeTheme

@Composable
fun AiChatToolLoadingChip(
    modifier: Modifier = Modifier,
    text: String = "Sedang memproses perangkat"
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = 12.dp, vertical = 6.dp
            ),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TypingDotsIndicator()
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AiChatToolLoadingChipPreview() {
    MyTeknoholeTheme {
        Box(Modifier.padding(10.dp)) {
            AiChatToolLoadingChip()
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AiChatToolLoadingChipPreviewDark() {
    MyTeknoholeTheme(darkTheme = true) {
        Box(Modifier.padding(10.dp)) {
            AiChatToolLoadingChip()
        }
    }
}