package com.teknohole.serakarsa.feature.iot.presentation.device

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.teknohole.serakarsa.core.common.result.UiResource
import com.teknohole.serakarsa.core.common.utils.dataOrNull
import com.teknohole.serakarsa.core.designsystem.R as CoreR
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaBackButton
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaDropdownMenu
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaDropdownMenuItem
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaShimmerPlaceholder
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsDelete
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsMoreVert
import com.teknohole.serakarsa.core.domain.model.iot.IotDevice
import com.teknohole.serakarsa.core.domain.model.iot.IotStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IotDeviceDetailTopBar(
    modifier: Modifier = Modifier,
    onNavigateBack: () -> Unit = {},
    deviceUiState: UiResource<IotDevice>,
    shimmerProgress: State<Float>,
    onDeleteClick: () -> Unit = {}
) {
    var dropdownMenuExpanded by remember { mutableStateOf(false) }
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
            val device = deviceUiState.dataOrNull()
            if (device != null) {

                val colors = MaterialTheme.colorScheme
                val statusColor = when (device.status) {
                    IotStatus.CONNECTED -> colors.primary
                    IotStatus.DISCONNECTED -> colors.error
                    else -> colors.onSurfaceVariant
                }
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            device.name,
                            modifier = Modifier.weight(1f).padding(end = 8.dp),
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            device.status?.label ?: "Belum diketahui",
                            modifier = Modifier
                                .background(statusColor.copy(alpha = 0.09f), MaterialTheme.shapes.medium)
                                .padding(horizontal = 8.dp, vertical = 3.dp),
                            color = statusColor,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                    Text(
                        listOf(device.model, device.serial).filter { it.isNotBlank() }.joinToString("  •  "),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                }
            } else if (deviceUiState is UiResource.Loading) {
                Column {
                    SerakarsaShimmerPlaceholder(
                        shimmerProgress,
                        modifier = Modifier
                            .height(12.dp)
                            .width(50.dp)
                    )
                    SerakarsaShimmerPlaceholder(
                        shimmerProgress,
                        modifier = Modifier
                            .height(12.dp)
                            .width(40.dp)
                    )
                }
            }
        },
        navigationIcon = {
            SerakarsaBackButton(
                onNavigateBack = onNavigateBack
            )
        },
        actions = {
            SerakarsaDropdownMenu(
                expanded = dropdownMenuExpanded,
                onDismissRequest = { dropdownMenuExpanded = false },
                anchor = {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .clickable {
                                dropdownMenuExpanded = true
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            MaterialSymbolsMoreVert,
                            contentDescription = stringResource(CoreR.string.core_cd_btn_more),
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                },

                ) {
                SerakarsaDropdownMenuItem(
                    text = "Hapus",
                    leadingIcon = MaterialSymbolsDelete,
                    onClick = {
                        dropdownMenuExpanded = false
                        onDeleteClick()
                    },
                    destructive = true
                )
            }
        }
    )
}
