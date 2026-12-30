package com.teknohole.feature.home.presentation.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.teknohole.designsystem.components.MyTeknoholeCard
import com.teknohole.designsystem.components.MyTeknoholePhotoProfile
import com.teknohole.feature.home.R

@Composable
fun HomeScreenProfileWelcome(
    modifier: Modifier = Modifier,
    fullName: String,
    email: String,
    profilePicture: String? = null
) {
    MyTeknoholeCard(modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MyTeknoholePhotoProfile(imageUrl = profilePicture, size = 48.dp)
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    stringResource(
                        R.string.home_title_greeting,
                        fullName
                    ),
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    email, style = MaterialTheme.typography.bodySmall.copy(
                        MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }
    }
}
