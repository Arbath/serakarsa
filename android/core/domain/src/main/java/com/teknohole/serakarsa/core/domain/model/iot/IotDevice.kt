package com.teknohole.serakarsa.core.domain.model.iot

data class IotDevice(
    val id: String,
    val name: String,
    val serial: String,
    val model: String,
    val features: List<IotDeviceFeature>,
    val status: IotStatus? = null
)

val DummyIoTDevices = listOf(
    IotDevice(
        id = "1",
        name = "Iot green house",
        serial = "8373847",
        model = "esp32",
        features = listOf<IotDeviceFeature>(
            IotDeviceFeature.HUMIDITY,
            IotDeviceFeature.TEMPERATURE,
            IotDeviceFeature.RELAY
        ),
        status = IotStatus.CONNECTED,
    ),
    IotDevice(
        id = "2",
        name = "Iot green house 2",
        serial = "8373856",
        model = "esp32",
        features = listOf<IotDeviceFeature>(
            IotDeviceFeature.HUMIDITY,
            IotDeviceFeature.TEMPERATURE,
            IotDeviceFeature.RELAY
        ),
        status = IotStatus.DISCONNECTED,
    ),
    IotDevice(
        id = "3",
        name = "Iot green house 3",
        serial = "8373844",
        model = "esp32",
        features = listOf<IotDeviceFeature>(
            IotDeviceFeature.HUMIDITY,
            IotDeviceFeature.TEMPERATURE,
            IotDeviceFeature.RELAY
        ),
        status = IotStatus.SUSPENDED,
    ),
)