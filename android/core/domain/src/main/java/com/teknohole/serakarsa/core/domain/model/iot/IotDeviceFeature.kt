package com.teknohole.serakarsa.core.domain.model.iot

enum class IotDeviceFeature(
    val value: String, val label: String
) {
    TEMPERATURE("temperature_sensor", "Sensor Temperatur"),
    HUMIDITY(
        "humidity_sensor",
        "Sensor Kelembaban"
    ),
    RELAY("relay_control", "Kontrol Relay")
}
