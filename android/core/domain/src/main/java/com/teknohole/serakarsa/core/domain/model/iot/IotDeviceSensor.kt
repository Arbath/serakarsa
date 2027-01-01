package com.teknohole.serakarsa.core.domain.model.iot

data class IotDeviceSensor(
    val id: String,
    val name: String,
    val model: IotSensorModel,
    val data: IotDeviceSensorData?,
    val deviceId: String
)

val DummyIoTDeviceSensors = listOf(
    IotDeviceSensor(
        id = "1",
        name = "sensor kebun",
        model = IotSensorModel.DHT22,
        data = IotDeviceSensorData.IotSensorDataDHT22(temperature = 32.0, humidity = 50.0),
        deviceId = "1"
    ),
    IotDeviceSensor(
        id = "2",
        name = "sensor kebunnnnn",
        model = IotSensorModel.DHT22,
        data = IotDeviceSensorData.IotSensorDataDHT22(temperature = 29.0, humidity = 48.0),
        deviceId = "2"
    ),
    IotDeviceSensor(
        id = "3",
        name = "sensor gak tau",
        model = IotSensorModel.DHT22,
        data = IotDeviceSensorData.IotSensorDataDHT22(temperature = 33.0, humidity = 45.0),
        deviceId = "3"
    ),
)