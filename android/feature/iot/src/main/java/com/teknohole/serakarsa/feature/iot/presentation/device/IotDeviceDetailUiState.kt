package com.teknohole.serakarsa.feature.iot.presentation.device

import com.teknohole.serakarsa.core.common.result.UiResource
import com.teknohole.serakarsa.core.common.state.FormField
import com.teknohole.serakarsa.core.common.utils.UiText
import com.teknohole.serakarsa.core.domain.model.iot.IotDevice
import com.teknohole.serakarsa.core.domain.model.iot.IotDeviceSensor
import com.teknohole.serakarsa.core.domain.model.iot.IotRelay
import com.teknohole.serakarsa.feature.iot.domain.model.IotRelaysSchedule

data class IotDeviceDetailUiState(
    val deviceState: UiResource<IotDevice> = UiResource.Loading(),
    val sensorsState: UiResource<List<IotDeviceSensor>> = UiResource.Loading(),
    val relaysState: UiResource<List<IotRelay>> = UiResource.Loading(),
    val schedulesState: UiResource<List<IotRelaysSchedule>> = UiResource.Loading(),

    val updatingRelays: Set<String> = emptySet(),
    val relayActionErrors: Map<String, UiText> = emptyMap(),

    val sensorStreamErrors: Map<String, UiText> = emptyMap(),

    val isDeletingItem: Boolean = false,
    val isUpdatingItem: Boolean = false,

    val showDeleteScheduleDialog: Boolean = false,
    val deleteTargetScheduleId: String? = null,

    val showDeleteDeviceDialog: Boolean = false,

    val showEditSensorDialog: Boolean = false,
    val editingSensorId: String? = null,
    val sensorUpdateForm: FormField<String> = FormField(value = ""),
)
