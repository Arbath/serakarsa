package com.teknohole.feature.aichat.presentation.aichat.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teknohole.designsystem.components.MyTeknoholeBoxIcon
import com.teknohole.designsystem.icons.LucideBotMessageSquare
import com.teknohole.designsystem.theme.MyTeknoholeTheme

@Composable
fun AiChatEmptyState(
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        MyTeknoholeBoxIcon(
            iconImageVector = LucideBotMessageSquare,
            contentDescription = "AI Assistant",
            iconSize = 32,
            boxInnerPadding = 24,
            iconColor = MaterialTheme.colorScheme.onPrimaryContainer,
            backgroundColor = MaterialTheme.colorScheme.primaryContainer,
            shape = CircleShape
        )
        Spacer(Modifier.size(20.dp))
        Text(
            text = "Belum ada percakapan",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.size(8.dp))
        Text(
            text = "Mulai percakapan dengan AI untuk mengontrol device, membuat jadwal, atau mengontrol perangkat IoT anda",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 340.dp)
        )

    }
}

@Preview(showBackground = true)
@Composable
private fun AiChatEmptyStatePreview() {
    MyTeknoholeTheme {
        AiChatEmptyState()
    }
}

@Preview(showSystemUi = true)
@Composable
private fun AiChatEmptyStatePreviewDark() {
    MyTeknoholeTheme(darkTheme = true) {
        AiChatEmptyState(Modifier.background(color = MaterialTheme.colorScheme.surface))
    }
}