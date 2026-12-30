package com.teknohole.feature.home.presentation.home

import com.teknohole.core.common.utils.UiText
import com.teknohole.core.domain.model.User
import com.teknohole.core.domain.model.iot.IotDevice
import com.teknohole.core.domain.model.iot.IotDeviceSensor

data class HomeIotDeviceUiItem(
    val device: IotDevice,

    val isSensorLoading: Boolean = true,
    val sensors: List<IotDeviceSensor> = emptyList(),
    val sensorErrorMessage: UiText? = null,
)

data class HomeUiState(
    val profile: User? = null,
    val iotDevices: List<HomeIotDeviceUiItem> = emptyList(),

    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val errorMessage: UiText? = null,

    val isLoadingCheckIotService: Boolean = false,

    val isCreditVisible: Boolean = false,
    val starredService: MyTeknoholeServices = MyTeknoholeServices.IOT,
)

enum class MyTeknoholeServices {
    IOT, HOSTING, WEBSITE,
}