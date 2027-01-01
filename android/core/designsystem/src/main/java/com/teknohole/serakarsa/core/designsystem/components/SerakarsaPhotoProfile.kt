package com.teknohole.serakarsa.core.designsystem.components

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.teknohole.serakarsa.core.designsystem.R
import com.teknohole.serakarsa.core.designsystem.theme.SerakarsaTheme

@Composable
fun SerakarsaPhotoProfile(
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
    imageUrl: Any?,
    withShadow: Boolean = false,
) {
    AsyncImage(
        model = imageUrl,
        placeholder = painterResource(R.drawable.zeta),
        fallback = painterResource(R.drawable.zeta),
        error = painterResource(R.drawable.zeta),
        contentScale = ContentScale.Crop,
        contentDescription = stringResource(R.string.core_cd_photo_profile),
        modifier = modifier
            .size(size)
            .then(
                if (withShadow) {
                    Modifier.dropShadow(
                        shape = CircleShape,
                        shadow = Shadow(
                            radius = 0.dp,
                            spread = 2.dp,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            alpha = 0.2f,
                        ),

                        )
                } else {
                    Modifier
                }
            )
            .clip(
                CircleShape
            )
    )
}

@Preview(showBackground = true)
@Composable
private fun SerakarsaPhotoProfilePreview() {
    SerakarsaTheme {
        SerakarsaPhotoProfile(
            withShadow = true,
            imageUrl = null
        )
    }
}