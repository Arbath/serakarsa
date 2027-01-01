package com.teknohole.serakarsa.core.domain.model.iot.request

data class ControlDeviceRelaysRequest(
    val relay: List<String>,
    val status: Boolean
)