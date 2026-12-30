package com.teknohole.feature.auth.presentation.resetpass

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teknohole.designsystem.components.MyTeknoholeBoxIcon
import com.teknohole.designsystem.components.MyTeknoholeFilledButton
import com.teknohole.designsystem.icons.MaterialSymbolsVerified
import com.teknohole.designsystem.theme.MyTeknoholeTheme

@Composable
fun ResetPassDoneScreen(
    onNavigateLogin: () -> Unit,
) {
    Scaffold { innerPadding ->
        ResetPassDoneContent(
            onNavigateLogin = onNavigateLogin,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Composable
private fun ResetPassDoneContent(
    onNavigateLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isVisible = true
    }

    val iconScale by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0.5f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "IconScaleAnimation"
    )

    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(animationSpec = tween(500)) + slideInVertically(
            initialOffsetY = { 100 },
            animationSpec = tween(500)
        ),
        modifier = modifier.fillMaxSize()
    ) {
        Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(
                    start = 24.dp,
                    end = 24.dp,
                    bottom = 24.dp,
                    top = 12.dp
                ),
        ) {
            MyTeknoholeBoxIcon(
                iconImageVector = MaterialSymbolsVerified,
                contentDescription = "Password berhasil diubah!",
                iconScale = iconScale
            )

            Spacer(Modifier.size(12.dp))
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "Password berhasil diubah!",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    "Silahkan login menggunakan password baru!",
                    style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                )
            }
            Spacer(Modifier.size(24.dp))

            MyTeknoholeFilledButton(
                onClick = onNavigateLogin,
                text = "Kembali ke login",
            )

        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ResetPassDoneContentPreview() {
    MyTeknoholeTheme {
        Scaffold { innerPadding ->
            ResetPassDoneContent(
                onNavigateLogin = {},
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ResetPassDoneContentPreviewDark() {
    MyTeknoholeTheme(darkTheme = true) {
        Scaffold { innerPadding ->
            ResetPassDoneContent(
                onNavigateLogin = {},
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}