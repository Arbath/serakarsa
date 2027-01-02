package com.teknohole.serakarsa.core.domain.model.iot

data class IotRelay(
    val id: String,
    val relay: String,
    val name: String,
    val description: String,
    val status: Boolean,
    val deviceId: String,
    val lastOnlineAt: String? = null,
    val lastOfflineAt: String? = null,
    val updatedAt: String? = null,
)


val DummyIotRelays = listOf<IotRelay>(
    IotRelay(
        id = "1",
        relay = "R1",
        name = "katup 1",
        description = "Katup pertama",
        deviceId = "1",
        status = true,
    ),
    IotRelay(
        id = "2",
        relay = "R2",
        name = "katup 2 panjang ini namanya misalnya gitu kan biar apa gitu kan",
        description = "Katup kedua",
        deviceId = "2",
        status = false,
    ),
    IotRelay(
        id = "3",
        relay = "R3",
        name = "katup 3",
        description = "Pompa air utama",
        deviceId = "1",
        status = false,
    ),
)

