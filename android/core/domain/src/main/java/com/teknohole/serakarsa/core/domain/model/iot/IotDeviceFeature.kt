package com.teknohole.serakarsa.core.domain.model.iot

data class IotDeviceFeature(val value: String, val label: String) {
    companion object {
        val TEMPERATURE = IotDeviceFeature("temperature_sensor", "Sensor Temperatur")
        val HUMIDITY = IotDeviceFeature("humidity_sensor", "Sensor Kelembaban")
        val RELAY = IotDeviceFeature("relay_control", "Kontrol Relay")
        val TELEMETRY = IotDeviceFeature("telemetry", "Telemetri")
    }
}
