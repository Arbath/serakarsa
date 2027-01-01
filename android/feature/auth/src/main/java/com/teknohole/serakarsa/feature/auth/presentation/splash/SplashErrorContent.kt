package com.teknohole.serakarsa.feature.auth.presentation.splash

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaFilledButton
import com.teknohole.serakarsa.core.designsystem.theme.SerakarsaTheme
import com.teknohole.serakarsa.core.designsystem.R as CoreR


@Composable
fun SplashErrorContent(
    message: String,
    onRetry: () -> Unit,
    isRetrying: Boolean = false,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painterResource(CoreR.drawable.app_logo),
            contentDescription = stringResource(CoreR.string.core_cd_app_logo),
        )
        Spacer(Modifier.height(32.dp))
        Text(
            "Tidak dapat memeriksa sesi",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))
        Text(
            message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(24.dp))
        SerakarsaFilledButton(
            onClick = onRetry,
            enabled = !isRetrying,
            isLoading = isRetrying,
            text = "Coba Lagi",
            filledWidth = false
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewSplashError() {
    SerakarsaTheme {
        SplashErrorContent(
            message = "Tidak dapat memeriksa sesi",
            onRetry = {}
        )
    }
}
