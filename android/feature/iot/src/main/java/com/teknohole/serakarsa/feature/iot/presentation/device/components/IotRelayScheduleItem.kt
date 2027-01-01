package com.teknohole.serakarsa.feature.iot.presentation.device.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teknohole.serakarsa.core.designsystem.R as CoreR
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaCard
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaChip
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaDropdownMenu
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaDropdownMenuItem
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsBolt
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsDelete
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsEdit
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsMoreVert
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsSchedule
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsTimelapse
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsToggleOn
import com.teknohole.serakarsa.core.designsystem.theme.Dimensions
import com.teknohole.serakarsa.core.designsystem.theme.IconRole
import com.teknohole.serakarsa.core.designsystem.theme.SerakarsaTheme
import com.teknohole.serakarsa.core.designsystem.theme.cardTitle
import com.teknohole.serakarsa.core.designsystem.theme.iconColors
import com.teknohole.serakarsa.feature.iot.R as IotR
import com.teknohole.serakarsa.feature.iot.domain.model.DummyIotRelaysSchedule
import com.teknohole.serakarsa.feature.iot.domain.model.IotRelaysSchedule
import com.teknohole.serakarsa.feature.iot.presentation.utils.formatDurationText
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun IotRelaysScheduleItem(
    modifier: Modifier = Modifier,
    schedule: IotRelaysSchedule,
    onDeleteClick: () -> Unit = {},
    onNavigateToScheduleForm: (scheduleId: String) -> Unit = {}
) {
    var dropdownMenuExpanded by remember { mutableStateOf(false) }

    val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    val zoneFormatter = DateTimeFormatter.ofPattern("z", Locale("id", "ID"))

    val timeZone =
        schedule.time.atDate(LocalDate.now()).atZone(ZoneId.systemDefault()).format(zoneFormatter)

    val annotatedText = buildAnnotatedString {
        append("Durasi: ")
        withStyle(
            style = SpanStyle(
                fontWeight = FontWeight.Bold
            ),
        ) {
            append(formatDurationText(schedule.duration.toLong()))
        }
    }
    Box(
        modifier = Modifier.fillMaxWidth()
    ) {
        SerakarsaCard(modifier.fillMaxWidth()) {
            Column {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        MaterialSymbolsSchedule,
                        null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        schedule.name,
                        style = MaterialTheme.typography.cardTitle,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 48.dp)
                    )

                }
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        schedule.time.format(timeFormatter),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.alignByBaseline()
                    )
                    Text(
                        timeZone,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.alignByBaseline()
                    )
                }
                Spacer(Modifier.size(Dimensions.cardGap))
                SerakarsaChip(
                    text = if (schedule.status) "Menyalakan Relay" else "Mematikan Relay",
                    onSurfaceColor = if (schedule.status) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                    surfaceColor = if (schedule.status) MaterialTheme.colorScheme.surfaceContainer else MaterialTheme.colorScheme.iconColors(IconRole.Danger).background,
                    prefixIcon = {
                        Icon(
                            MaterialSymbolsBolt,
                            null,
                            tint = if (schedule.status) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                )
                Spacer(Modifier.size(Dimensions.cardGap))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        MaterialSymbolsTimelapse,
                        null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        annotatedText,
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal)
                    )
                }
                Spacer(Modifier.size(Dimensions.cardGap))
                if (schedule.repeatWeekdays != null)
                    DayOfWeekListChip(selectedDay = schedule.repeatWeekdays)
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 10.dp),
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            "Relay Target:",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            if (schedule.relays.isEmpty()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        MaterialSymbolsToggleOn,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        stringResource(IotR.string.iot_target_empty),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            schedule.relays.forEach { relay ->
                                Box(
                                    modifier = Modifier
                                        .clip(MaterialTheme.shapes.small)
                                        .background(color = MaterialTheme.colorScheme.surfaceContainerHigh)
                                        .padding(vertical = 2.dp, horizontal = 6.dp),
                                ) {
                                    Text(
                                        relay,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        Box(
            Modifier
                .matchParentSize()
                .padding(8.dp)
        ) {
            SerakarsaDropdownMenu(
                expanded = dropdownMenuExpanded,
                onDismissRequest = { dropdownMenuExpanded = false },
                anchor = {
                    Box(
                        modifier = Modifier
                            .size(Dimensions.touchTarget)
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
                modifier = Modifier
                    .align(Alignment.TopEnd),
            ) {
                SerakarsaDropdownMenuItem(
                    text = "Edit",
                    leadingIcon = MaterialSymbolsEdit,
                    onClick = {
                        dropdownMenuExpanded = false
                        onNavigateToScheduleForm(schedule.id)
                    }
                )
                HorizontalDivider(Modifier.padding(horizontal = 6.dp))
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
    }
}

@Preview(showBackground = true)
@Composable
private fun IotRelayItemPreview() {
    SerakarsaTheme {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            DummyIotRelaysSchedule.forEach { schedule ->
                IotRelaysScheduleItem(
                    schedule = schedule
                )
            }
        }
    }
}
