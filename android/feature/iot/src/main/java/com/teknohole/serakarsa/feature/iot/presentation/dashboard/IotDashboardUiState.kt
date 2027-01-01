package com.teknohole.serakarsa.feature.iot.presentation.dashboard

import com.teknohole.serakarsa.core.common.result.UiResource
import com.teknohole.serakarsa.core.common.state.FormField
import com.teknohole.serakarsa.core.domain.model.iot.IotDevice
import com.teknohole.serakarsa.core.domain.model.iot.IotDeviceSensor

data class IotDashboardUiState(
    val devicesState: UiResource<List<IotDeviceUiItem>> = UiResource.Loading(),

    val nameUpdateForm: FormField<String> = FormField(value = ""),
    val editingDeviceId: String? = null,
    val showUpdateNameDialog: Boolean = false,
    val isUpdatingDeviceName: Boolean = false
)

data class IotDeviceUiItem(
    val device: IotDevice,

    val sensorsState: UiResource<List<IotDeviceSensor>> = UiResource.Loading()
)

