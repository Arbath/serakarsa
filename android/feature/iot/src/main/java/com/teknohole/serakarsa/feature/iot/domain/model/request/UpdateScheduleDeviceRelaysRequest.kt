package com.teknohole.serakarsa.feature.iot.domain.model.request

import java.time.DayOfWeek
import java.time.LocalTime

data class UpdateScheduleDeviceRelaysRequest(
    val name: String?,
    val relay: List<String>?,
    val status: Boolean?,
    val time: LocalTime?,
    val duration: Int?,
    val repeatWeekdays: List<DayOfWeek>?,
)