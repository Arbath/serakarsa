package com.teknohole.serakarsa.feature.iot.data.mapper

import com.teknohole.serakarsa.core.data.mapper.fromBooleanToStringRelayStatus
import com.teknohole.serakarsa.feature.iot.data.source.remote.dto.AddScheduleDeviceRelaysRequestDto
import com.teknohole.serakarsa.feature.iot.data.source.remote.dto.UpdateScheduleDeviceRelaysRequestDto
import com.teknohole.serakarsa.feature.iot.domain.model.request.AddScheduleDeviceRelaysRequest
import com.teknohole.serakarsa.feature.iot.domain.model.request.UpdateScheduleDeviceRelaysRequest
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

fun AddScheduleDeviceRelaysRequest.toDto(
    localZone: ZoneId = ZoneId.systemDefault()
): AddScheduleDeviceRelaysRequestDto {
    val referenceDate = LocalDate.now(localZone)
    val utcTime = localTimeToUtc(time, referenceDate, localZone)

    return AddScheduleDeviceRelaysRequestDto(
        name = name,
        relay = relay,
        status = status.fromBooleanToStringRelayStatus(),
        time = utcTime.toString(),
        duration = duration,
        repeat = repeatWeekdays?.toUtcDtoStrings(time, referenceDate, localZone)
    )
}

fun UpdateScheduleDeviceRelaysRequest.toDto(
    localZone: ZoneId = ZoneId.systemDefault()
): UpdateScheduleDeviceRelaysRequestDto {
    val referenceDate = LocalDate.now(localZone)
    val utcTime = time?.let { localTimeToUtc(it, referenceDate, localZone) }

    return UpdateScheduleDeviceRelaysRequestDto(
        name = name,
        relay = relay,
        status = status?.fromBooleanToStringRelayStatus(),
        time = utcTime?.toString(),
        duration = duration,
        repeat = repeatWeekdays?.toUtcDtoStrings(time, referenceDate, localZone)
    )
}

private fun List<DayOfWeek>.toUtcDtoStrings(
    localTime: LocalTime?,
    referenceDate: LocalDate,
    localZone: ZoneId
): List<String> = map { day ->
    val targetDay = if (localTime != null) {
        localDayToUtc(day, localTime, referenceDate, localZone)
    } else {
        day
    }
    targetDay.name.lowercase().replaceFirstChar { char -> char.uppercase() }
}