package com.teknohole.serakarsa.core.domain.model.iot

enum class IotStatus(val value: String, val label: String) {
    CONNECTED("CONNECTED", "Online"), DISCONNECTED(
        "DISCONNECTED",
        "Offline"
    ),
    SUSPENDED("SUSPENDED", "Suspend")
}