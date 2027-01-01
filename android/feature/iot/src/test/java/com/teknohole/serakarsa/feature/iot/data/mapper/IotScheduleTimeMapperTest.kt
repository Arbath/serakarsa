package com.teknohole.serakarsa.feature.iot.data.mapper

import com.teknohole.serakarsa.feature.iot.data.source.remote.dto.ScheduleDeviceRelaysResponseDto
import com.teknohole.serakarsa.feature.iot.domain.model.request.AddScheduleDeviceRelaysRequest
import com.teknohole.serakarsa.feature.iot.domain.model.request.UpdateScheduleDeviceRelaysRequest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.ZoneId

class IotScheduleTimeMapperTest {

    private val wibZone: ZoneId = ZoneId.of("Asia/Jakarta") // UTC+7
    private val utcMinus5Zone: ZoneId = ZoneId.of("UTC-05:00")

    @Test
    fun responseDtoToDomain_convertsUtcToLocalTimeSameDay() {
        val dto = createResponseDto(
            time = "06:00:00",
            repeat = listOf("Monday", "Wednesday")
        )

        val domain = dto.toDomain(localZone = wibZone)

        assertEquals(LocalTime.of(13, 0), domain.time)
        assertEquals(listOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY), domain.repeatWeekdays)
    }

    @Test
    fun responseDtoToDomain_shiftsRepeatDayForwardWhenCrossingMidnightToLocal() {
        val dto = createResponseDto(
            time = "20:00",
            repeat = listOf("Sunday", "Tuesday")
        )

        val domain = dto.toDomain(localZone = wibZone)

        assertEquals(LocalTime.of(3, 0), domain.time)
        assertEquals(listOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY), domain.repeatWeekdays)
    }

    @Test
    fun responseDtoToDomain_shiftsRepeatDayBackwardForNegativeOffset() {
        val dto = createResponseDto(
            time = "02:00",
            repeat = listOf("Monday")
        )

        val domain = dto.toDomain(localZone = utcMinus5Zone)

        assertEquals(LocalTime.of(21, 0), domain.time)
        assertEquals(listOf(DayOfWeek.SUNDAY), domain.repeatWeekdays)
    }

    @Test
    fun responseDtoToDomain_supportsOffsetTimeFormatWithZ() {
        val dto = createResponseDto(
            time = "18:30:00Z",
            repeat = listOf("Friday")
        )

        val domain = dto.toDomain(localZone = wibZone)

        assertEquals(LocalTime.of(1, 30), domain.time)
        assertEquals(listOf(DayOfWeek.SATURDAY), domain.repeatWeekdays)
    }

    @Test
    fun addRequestToDto_convertsLocalToUtcSameDay() {
        val request = AddScheduleDeviceRelaysRequest(
            name = "Siram Siang",
            relay = listOf("relay_1"),
            status = true,
            time = LocalTime.of(13, 30),
            duration = 60,
            repeatWeekdays = listOf(DayOfWeek.MONDAY, DayOfWeek.THURSDAY)
        )

        val dto = request.toDto(localZone = wibZone)

        assertEquals("06:30", dto.time)
        assertEquals(listOf("Monday", "Thursday"), dto.repeat)
    }

    @Test
    fun addRequestToDto_shiftsRepeatDayBackwardWhenCrossingMidnightToUtc() {
        val request = AddScheduleDeviceRelaysRequest(
            name = "Siram Dini Hari",
            relay = listOf("relay_1"),
            status = true,
            time = LocalTime.of(1, 15),
            duration = 30,
            repeatWeekdays = listOf(DayOfWeek.MONDAY, DayOfWeek.SUNDAY)
        )

        val dto = request.toDto(localZone = wibZone)

        assertEquals("18:15", dto.time)
        assertEquals(listOf("Sunday", "Saturday"), dto.repeat)
    }

    @Test
    fun updateRequestToDto_convertsLocalToUtcAndHandlesNullTime() {
        val requestWithTime = UpdateScheduleDeviceRelaysRequest(
            name = "Update",
            relay = listOf("relay_1"),
            status = false,
            time = LocalTime.of(2, 0),
            duration = 15,
            repeatWeekdays = listOf(DayOfWeek.WEDNESDAY)
        )

        val dtoWithTime = requestWithTime.toDto(localZone = wibZone)
        assertEquals("19:00", dtoWithTime.time)
        assertEquals(listOf("Tuesday"), dtoWithTime.repeat)

        val requestWithoutTime = UpdateScheduleDeviceRelaysRequest(
            name = "Rename Only",
            relay = null,
            status = null,
            time = null,
            duration = null,
            repeatWeekdays = listOf(DayOfWeek.WEDNESDAY)
        )

        val dtoWithoutTime = requestWithoutTime.toDto(localZone = wibZone)
        assertNull(dtoWithoutTime.time)
        assertEquals(listOf("Wednesday"), dtoWithoutTime.repeat)
    }

    @Test
    fun roundTrip_localToUtcDtoAndBackToLocalDomain_isSymmetric() {
        val originalLocalTime = LocalTime.of(4, 45)
        val originalDays = listOf(DayOfWeek.MONDAY, DayOfWeek.FRIDAY, DayOfWeek.SUNDAY)

        val request = AddScheduleDeviceRelaysRequest(
            name = "Test Roundtrip",
            relay = listOf("relay_1"),
            status = true,
            time = originalLocalTime,
            duration = 120,
            repeatWeekdays = originalDays
        )

        val requestDto = request.toDto(localZone = wibZone)
        val responseDto = createResponseDto(
            time = requestDto.time,
            repeat = requestDto.repeat.orEmpty()
        )
        val resultDomain = responseDto.toDomain(localZone = wibZone)

        assertEquals(originalLocalTime, resultDomain.time)
        assertEquals(originalDays, resultDomain.repeatWeekdays)
    }

    private fun createResponseDto(
        time: String,
        repeat: List<String>
    ) = ScheduleDeviceRelaysResponseDto(
        id = "sched-1",
        name = "Test Schedule",
        relay = listOf("relay_1"),
        status = "ON",
        time = time,
        duration = 60,
        repeat = repeat,
        createdAt = "2026-12-16T00:00:00Z",
        updatedAt = null,
        deviceId = "dev-1"
    )
}
