package com.teknohole.feature.auth.presentation.splash

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.teknohole.core.common.utils.UiText
import com.teknohole.designsystem.components.MyTeknoholeFilledButton
import com.teknohole.designsystem.theme.MyTeknoholeTheme
import com.teknohole.designsystem.R as CoreR


@Composable
fun SplashScreen(
    viewModel: SplashViewModel = hiltViewModel(),
    onNavigateToLogin: (message: UiText) -> Unit,
    onNavigateToHome: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(state) {
        when (state) {
            is SplashState.GoToHome -> onNavigateToHome()
            is SplashState.GoToLogin -> onNavigateToLogin((state as SplashState.GoToLogin).message)
            SplashState.Loading,
            is SplashState.Error -> Unit
        }
    }

    when (val currentState = state) {
        is SplashState.Error -> {
            SplashErrorContent(
                message = currentState.message.asString(context),
                onRetry = viewModel::retry
            )
        }

        else -> SplashContent()
    }

}

@Composable
fun SplashContent(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(color = MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painterResource(CoreR.drawable.app_logo),
            contentDescription = stringResource(CoreR.string.core_cd_app_logo),
        )
        CircularProgressIndicator(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 40.dp),
            color = MaterialTheme.colorScheme.primary,
            strokeWidth = 6.dp
        )
    }
}

@Composable
fun SplashErrorContent(
    message: String,
    onRetry: () -> Unit,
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
        MyTeknoholeFilledButton(
            onClick = onRetry,
            text = "Coba Lagi",
            filledWidth = false
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewSplashScreen() {
    MyTeknoholeTheme {
//        SplashContent()
        SplashErrorContent(
            message = "Tidak dapat memeriksa sesi",
            onRetry = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewSplashScreenDark() {
    MyTeknoholeTheme(darkTheme = true) {
        SplashContent()
    }
}