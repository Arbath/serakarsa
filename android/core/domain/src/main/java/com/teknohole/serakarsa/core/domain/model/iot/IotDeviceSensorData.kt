package com.teknohole.serakarsa.core.domain.model.iot

sealed interface IotDeviceSensorData {

    data class IotSensorDataDHT22(
        val temperature: Double,
        val humidity: Double
    ) : IotDeviceSensorData

}
//contoh
//data class IotSensorDHT11(
//    val temperature: Double
//) : IotDeviceSensorData