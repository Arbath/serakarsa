package com.teknohole.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.teknohole.designsystem.theme.MyTeknoholeTheme
import com.teknohole.designsystem.theme.statusActiveGreenLight

@Composable
fun MyTeknoholeDot(
    modifier: Modifier = Modifier,
    size: Dp = 6.dp,
    color: Color = statusActiveGreenLight
) {
    Box(
        modifier.clip(shape = CircleShape).size(size).background(color = color)
    )
}

@Preview(showBackground = true)
@Composable
private fun MyTeknoholeDotPreview() {
    MyTeknoholeTheme {
        Box(Modifier.padding(12.dp)) {
            MyTeknoholeDot()
        }
    }
}