package com.teknohole.serakarsa.feature.iot.domain.model

import com.teknohole.serakarsa.core.domain.model.iot.DummyIotRelays
import java.time.DayOfWeek
import java.time.LocalTime

data class IotRelaysSchedule(
    val id: String,
    val name: String,
    val relays: List<String>,
    val status: Boolean,
    val time: LocalTime,
    val duration: Int,
    val repeatWeekdays: List<DayOfWeek>?,
)

val DummyIotRelaysSchedule = listOf(
    IotRelaysSchedule(
        id = "1",
        name = "Penjadwalan 1",
        relays = DummyIotRelays.map { it.relay },
        status = true,
        time = LocalTime.of(13, 0, 0),
        duration = 5,
        repeatWeekdays = listOf(
            DayOfWeek.MONDAY,
            DayOfWeek.WEDNESDAY,
            DayOfWeek.FRIDAY
        )
    ),
    IotRelaysSchedule(
        id = "2",
        name = "Penjadwalan 2 ini coba",
        relays = DummyIotRelays.map { it.relay },
        status = false,
        time = LocalTime.of(7, 0, 0),
        duration = 5,
        repeatWeekdays = listOf(
            DayOfWeek.MONDAY,
            DayOfWeek.THURSDAY,
            DayOfWeek.SUNDAY
        )
    )
)