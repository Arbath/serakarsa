package com.teknohole.serakarsa.feature.account.presentation.account.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaBoxIcon
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaCard
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaPhotoProfile
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsEdit
import com.teknohole.serakarsa.core.designsystem.theme.Dimensions
import com.teknohole.serakarsa.core.designsystem.theme.cardTitle
import com.teknohole.serakarsa.feature.account.R

@Composable
fun AccountProfileCard(
    fullName: String,
    email: String,
    profilePicture: String?,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SerakarsaCard(
        modifier = modifier.fillMaxWidth(),
        padding = PaddingValues(Dimensions.contentPadding),
        shape = MaterialTheme.shapes.large
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimensions.cardGap)
        ) {
            AccountAvatar(
                fullName = fullName,
                profilePicture = profilePicture,
                size = 64.dp
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Dimensions.smallGap)
            ) {
                Text(
                    text = fullName,
                    style = MaterialTheme.typography.cardTitle,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = email,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onEditClick) {
                SerakarsaBoxIcon(
                    iconImageVector = MaterialSymbolsEdit,
                    contentDescription = stringResource(R.string.account_cd_edit_profile)
                )
            }
        }
    }
}

@Composable
fun AccountAvatar(
    fullName: String,
    profilePicture: String?,
    size: Dp,
    modifier: Modifier = Modifier
) {
    if (!profilePicture.isNullOrBlank()) {
        SerakarsaPhotoProfile(
            imageUrl = profilePicture,
            size = size,
            modifier = modifier
        )
        return
    }

    val initials = remember(fullName) { fullName.toInitials() }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    listOf(
                        MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.colorScheme.primary
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            style = MaterialTheme.typography.headlineSmall.copy(
                fontSize = (size.value * 0.36f).sp,
                fontWeight = FontWeight.Bold
            ),
            color = MaterialTheme.colorScheme.onPrimary
        )
    }
}

private fun String.toInitials(): String {
    val words = trim().split(" ").filter { it.isNotBlank() }
    val initials = words.take(2).mapNotNull { it.firstOrNull()?.uppercaseChar() }.joinToString("")
    return initials.ifBlank { "U" }
}
