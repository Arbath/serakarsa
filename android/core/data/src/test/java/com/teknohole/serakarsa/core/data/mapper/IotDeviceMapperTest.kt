package com.teknohole.serakarsa.core.data.mapper

import com.google.gson.Gson
import com.teknohole.serakarsa.core.data.source.remote.dto.iot.DeviceResponseDto
import com.teknohole.serakarsa.core.domain.model.iot.IotDeviceFeature
import com.teknohole.serakarsa.core.domain.model.iot.IotSensorModel
import org.junit.Assert.assertEquals
import org.junit.Test

class IotDeviceMapperTest {
    @Test
    fun mapsDynamicFeaturesAndRemovesDuplicateKeys() {
        val json = """{
            "id":"1", "name":"Greenhouse", "serial":"GH1", "model":"ESP32",
            "feature":["telemetry","relay","Relay Control","irrigation"," "],
            "user_id":null, "created_at":"2027-01-01T00:00:00Z"
        }"""
        val device = Gson().fromJson(json, DeviceResponseDto::class.java).toDomain()
        assertEquals(
            listOf(IotDeviceFeature.TELEMETRY, IotDeviceFeature.RELAY, IotDeviceFeature("irrigation", "irrigation")),
            device.features
        )
    }

    @Test
    fun unknownModelDoesNotThrow() {
        assertEquals(IotSensorModel.UNKNOWN, "new-hardware".toIotSensorModel())
    }
}
