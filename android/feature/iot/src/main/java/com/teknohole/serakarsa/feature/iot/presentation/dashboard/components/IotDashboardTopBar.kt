package com.teknohole.serakarsa.feature.iot.presentation.dashboard.components

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaBackButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IotDashboardTopBar(
    modifier: Modifier = Modifier,
    onNavigateBack: () -> Unit = {}
) {
    TopAppBar(
        modifier = modifier.dropShadow(
            shape = RectangleShape,
            shadow = Shadow(
                radius = 8.dp,
                offset = DpOffset(x = 0.dp, y = 1.dp),
                color = Color.Black,
                spread = 0.dp,
                alpha = 0.04f
            )
        ),
        title = {
            Text(
                "IoT Management",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        },
        navigationIcon = {
            SerakarsaBackButton(
                onNavigateBack = onNavigateBack
            )
        },
    )
}