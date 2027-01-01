package com.teknohole.serakarsa.feature.iot.presentation.schedule

import com.teknohole.serakarsa.core.common.result.UiResource
import com.teknohole.serakarsa.core.common.state.FormField
import com.teknohole.serakarsa.core.common.utils.UiText
import com.teknohole.serakarsa.core.domain.model.iot.IotRelay
import java.time.DayOfWeek
import java.time.LocalTime

data class IotRelayScheduleFormUiState(
    val name: FormField<String> = FormField(""),
    val time: FormField<LocalTime?> = FormField(null),
    val duration: FormField<String> = FormField(""),
    val repeatWeekdays: FormField<Set<DayOfWeek>> = FormField(emptySet()),
    val status: Boolean = true,
    val selectedRelays: FormField<Set<String>> = FormField(emptySet()),

    val availableRelays: UiResource<List<IotRelay>> = UiResource.Loading(),
    val isSubmitting: Boolean = false,
    val isLoadingSchedule: Boolean = false,
    val errorMessage: UiText? = null
)