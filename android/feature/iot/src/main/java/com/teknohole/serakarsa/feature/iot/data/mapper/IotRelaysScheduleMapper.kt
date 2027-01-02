package com.teknohole.serakarsa.feature.iot.data.mapper

import com.teknohole.serakarsa.core.data.mapper.fromStringStatusToBoolean
import com.teknohole.serakarsa.feature.iot.data.source.remote.dto.ScheduleDeviceRelaysResponseDto
import com.teknohole.serakarsa.feature.iot.domain.model.IotRelaysSchedule
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.OffsetTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.ZonedDateTime

fun ScheduleDeviceRelaysResponseDto.toDomain(
    localZone: ZoneId = ZoneId.systemDefault()
): IotRelaysSchedule {
    val referenceDate = LocalDate.now(localZone)

    return IotRelaysSchedule(
        id = id,
        name = name.orEmpty(),
        relays = relay,
        status = status.fromStringStatusToBoolean(),
        time = utcTimeToLocal(rawTime = time, referenceDate = referenceDate, localZone = localZone),
        duration = duration,
        repeatWeekdays = repeat.map { dayRaw ->
            val utcDay = DayOfWeek.valueOf(dayRaw.trim().uppercase())
            utcDayToLocal(
                utcDay = utcDay,
                rawUtcTime = time,
                referenceDate = referenceDate,
                localZone = localZone
            )
        }
    )
}

internal fun utcTimeToLocal(
    rawTime: String,
    referenceDate: LocalDate,
    localZone: ZoneId
): LocalTime = parseUtcTimeToLocalZoned(rawTime, referenceDate, localZone).toLocalTime()

internal fun utcDayToLocal(
    utcDay: DayOfWeek,
    rawUtcTime: String,
    referenceDate: LocalDate,
    localZone: ZoneId
): DayOfWeek {
    val dayDate = referenceDate.with(utcDay)
    return parseUtcTimeToLocalZoned(rawUtcTime, dayDate, localZone).dayOfWeek
}

private fun parseUtcTimeToLocalZoned(
    rawTime: String,
    referenceDate: LocalDate,
    localZone: ZoneId
): ZonedDateTime {
    val trimmed = rawTime.trim()
    val utcZoned = runCatching {
        OffsetTime.parse(trimmed).atDate(referenceDate).toZonedDateTime()
    }.getOrElse {
        val utcTime = LocalTime.parse(trimmed)
        ZonedDateTime.of(referenceDate, utcTime, ZoneOffset.UTC)
    }
    return utcZoned.withZoneSameInstant(localZone)
}

internal fun localTimeToUtc(
    localTime: LocalTime,
    referenceDate: LocalDate,
    localZone: ZoneId
): LocalTime = ZonedDateTime.of(referenceDate, localTime, localZone)
    .withZoneSameInstant(ZoneOffset.UTC)
    .toLocalTime()

internal fun localDayToUtc(
    localDay: DayOfWeek,
    localTime: LocalTime,
    referenceDate: LocalDate,
    localZone: ZoneId
): DayOfWeek {
    val dayDate = referenceDate.with(localDay)
    return ZonedDateTime.of(dayDate, localTime, localZone)
        .withZoneSameInstant(ZoneOffset.UTC)
        .dayOfWeek
}