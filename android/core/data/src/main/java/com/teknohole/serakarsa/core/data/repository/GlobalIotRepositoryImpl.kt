package com.teknohole.serakarsa.core.data.repository

import com.teknohole.serakarsa.core.common.error.Error
import com.teknohole.serakarsa.core.common.error.NetworkError
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.data.mapper.toDomain
import com.teknohole.serakarsa.core.data.mapper.toDto
import com.teknohole.serakarsa.core.data.mapper.toServiceStatus
import com.teknohole.serakarsa.core.data.source.remote.source.GlobalIotDeviceRemoteDataSource
import com.teknohole.serakarsa.core.datastore.IotPreferences
import com.teknohole.serakarsa.core.domain.model.ServiceStatus
import com.teknohole.serakarsa.core.domain.model.iot.IotDevice
import com.teknohole.serakarsa.core.domain.model.iot.IotDeviceSensor
import com.teknohole.serakarsa.core.domain.model.iot.IotRelay
import com.teknohole.serakarsa.core.domain.model.iot.request.ControlDeviceRelaysRequest
import com.teknohole.serakarsa.core.domain.model.iot.request.UpdateDeviceRequest
import com.teknohole.serakarsa.core.domain.model.iot.request.UpdateDeviceSensorRequest
import com.teknohole.serakarsa.core.domain.repository.GlobalIotManagerRepository
import com.teknohole.serakarsa.core.domain.repository.GlobalIotReadOnlyRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class GlobalIotRepositoryImpl @Inject constructor(
    private val remoteDataSource: GlobalIotDeviceRemoteDataSource,
    private val iotPreferences: IotPreferences
) : GlobalIotReadOnlyRepository, GlobalIotManagerRepository {
    private var cachedDevices: List<IotDevice>? = null
    private var cachedDeviceDetail: IotDevice? = null
    private var cachedDeviceSensors = mutableMapOf<String, List<IotDeviceSensor>>()
    private var cachedDeviceRelays = mutableMapOf<String, List<IotRelay>>()

    override suspend fun getDevices(forceRefresh: Boolean): Resource<List<IotDevice>, Error> {
        if (!forceRefresh && cachedDevices != null) {
            return Resource.Success(cachedDevices!!)
        }

        return when (val result = remoteDataSource.getDevices()) {
            is Resource.Success -> {
                val baseResponse = result.data
                val devicesDto = baseResponse.data
                if (baseResponse.success && devicesDto != null) {
                    val devices = devicesDto.map { it.toDomain() }
                    cachedDevices = devices
                    Resource.Success(devices)
                } else {
                    Resource.Error(
                        NetworkError.ApiMessage(
                            baseResponse.message ?: "Gagal memuat daftar perangkat"
                        )
                    )
                }
            }

            is Resource.Error -> Resource.Error(result.error)
            is Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun getDeviceById(
        forceRefresh: Boolean,
        id: String
    ): Resource<IotDevice, Error> {
        if (!forceRefresh && cachedDeviceDetail != null) {
            if (cachedDeviceDetail!!.id == id)
                return Resource.Success(cachedDeviceDetail!!)
        }
        return when (val result = remoteDataSource.getDeviceById(id)) {
            is Resource.Success -> {
                val baseResponse = result.data
                val deviceDto = baseResponse.data
                if (baseResponse.success && deviceDto != null) {
                    val device = deviceDto.toDomain()
                    cachedDeviceDetail = device
                    Resource.Success(device)
                } else {
                    Resource.Error(
                        NetworkError.ApiMessage(
                            baseResponse.message ?: "Gagal memuat perangkat"
                        )
                    )
                }
            }

            is Resource.Error -> Resource.Error(result.error)
            Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun checkIotServiceStatus(): Resource<ServiceStatus, Error> {
        val localResult = iotPreferences.getIotServiceStatus().first()
        if (!localResult.isNullOrEmpty()) {
            return Resource.Success(localResult.toServiceStatus())
        }

        return when (val remoteResult = remoteDataSource.checkIotServiceActivation()) {
            is Resource.Success -> {
                val baseResponse = remoteResult.data
                val serviceStatusDto = baseResponse.data
                if (baseResponse.success && serviceStatusDto != null) {
                    val serviceStatus = serviceStatusDto.toServiceStatus()
                    iotPreferences.saveIotServiceStatus(serviceStatusDto.status)
                    Resource.Success(serviceStatus)
                } else {
                    Resource.Error(
                        NetworkError.ApiMessage(
                            baseResponse.message ?: "Gagal memeriksa status layanan IoT"
                        )
                    )
                }
            }

            is Resource.Error -> Resource.Error(remoteResult.error)
            Resource.Loading -> Resource.Loading
        }

    }

    override suspend fun activateIotService(): Resource<ServiceStatus, Error> {
        return when (val result = remoteDataSource.activateIotService()) {
            is Resource.Success -> {
                val baseResponse = result.data
                val serviceStatusDto = baseResponse.data
                if (baseResponse.success && serviceStatusDto != null) {
                    val serviceStatus = serviceStatusDto.toServiceStatus()
                    iotPreferences.saveIotServiceStatus(serviceStatusDto.status)
                    Resource.Success(serviceStatus)
                } else {
                    Resource.Error(
                        NetworkError.ApiMessage(
                            baseResponse.message ?: "Gagal mengaktifkan layanan IoT"
                        )
                    )
                }
            }

            is Resource.Error -> Resource.Error(result.error)
            Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun getDeviceSensors(
        forceRefresh: Boolean,
        id: String
    ): Resource<List<IotDeviceSensor>, Error> {
        if (!forceRefresh && cachedDeviceSensors.containsKey(id)) {
            return Resource.Success(cachedDeviceSensors[id]!!)
        }

        return when (val result = remoteDataSource.getDeviceSensors(id)) {
            is Resource.Success -> {
                val baseResponse = result.data
                val sensorsDto = baseResponse.data
                if (baseResponse.success && sensorsDto != null) {
                    val sensors = sensorsDto.map { it.toDomain() }
                    cachedDeviceSensors[id] = sensors
                    Resource.Success(sensors)
                } else {
                    Resource.Error(
                        NetworkError.ApiMessage(
                            baseResponse.message ?: "Gagal memuat sensor"
                        )
                    )
                }
            }

            is Resource.Error -> Resource.Error(result.error)
            Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun getDeviceRelaysByDeviceId(
        forceRefresh: Boolean,
        id: String
    ): Resource<List<IotRelay>, Error> {
        if (!forceRefresh && cachedDeviceRelays.containsKey(id)) {
            return Resource.Success(cachedDeviceRelays[id]!!)
        }

        return when (val result = remoteDataSource.getDeviceRelaysByDeviceId(id)) {
            is Resource.Success -> {
                val baseResponse = result.data
                val responseDto = baseResponse.data
                if (baseResponse.success && responseDto != null) {
                    val iotRelays = responseDto.map { it.toDomain() }.sortedBy { it.relay }
                    cachedDeviceRelays[id] = iotRelays
                    Resource.Success(iotRelays)
                } else {
                    Resource.Error(
                        NetworkError.ApiMessage(
                            baseResponse.message ?: "Gagal memuat sensor"
                        )
                    )
                }
            }

            is Resource.Error -> Resource.Error(result.error)
            Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun updateDeviceById(
        id: String,
        request: UpdateDeviceRequest
    ): Resource<IotDevice, Error> {
        return when (val result = remoteDataSource.updateDeviceById(id, request.toDto())) {
            is Resource.Success -> {
                val baseResponse = result.data
                val responseDto = baseResponse.data
                if (baseResponse.success && responseDto != null) {
                    val updatedDevice = responseDto.toDomain()

                    if (cachedDeviceDetail?.id == updatedDevice.id) cachedDeviceDetail =
                        updatedDevice
                    cachedDevices = cachedDevices?.map {
                        if (it.id == updatedDevice.id) updatedDevice else it
                    }

                    Resource.Success(updatedDevice)
                } else {
                    Resource.Error(
                        NetworkError.ApiMessage(
                            baseResponse.message ?: "Gagal mengubah perangkat"
                        )
                    )
                }
            }

            is Resource.Error -> Resource.Error(result.error)
            Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun controlDeviceRelaysByDeviceId(
        id: String,
        request: ControlDeviceRelaysRequest
    ): Resource<Unit, Error> {
        return when (val result =
            remoteDataSource.controlDeviceRelaysByDeviceId(id, request.toDto())) {
            is Resource.Success -> {
                val baseResponse = result.data
                if (baseResponse.success) {

                    cachedDeviceRelays[id]?.let { currentRelays ->
                        cachedDeviceRelays[id] = currentRelays.map { relay ->
                            if (request.relay.contains(relay.relay)) {
                                relay.copy(status = request.status)
                            } else relay
                        }
                    }

                    Resource.Success(Unit)
                } else {
                    Resource.Error(
                        NetworkError.ApiMessage(
                            baseResponse.message ?: "Gagal mengubah status relay"
                        )
                    )
                }
            }

            is Resource.Error -> Resource.Error(result.error)
            Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun deleteDeviceById(id: String): Resource<Unit, Error> {
        return when (val result = remoteDataSource.deleteDeviceById(id)) {
            is Resource.Success -> {
                cachedDevices = cachedDevices?.filter { id != it.id }
                if (cachedDeviceDetail?.id == id) cachedDeviceDetail = null
                cachedDeviceSensors.remove(id)
                cachedDeviceRelays.remove(id)
                Resource.Success(Unit)
            }

            is Resource.Error -> Resource.Error(result.error)
            Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun updateDeviceSensorById(
        deviceId: String,
        sensorId: String,
        request: UpdateDeviceSensorRequest
    ): Resource<IotDeviceSensor, Error> {
        return when (val result =
            remoteDataSource.updateDeviceSensorById(deviceId, sensorId, request.toDto())) {
            is Resource.Success -> {
                val baseResponse = result.data
                val responseDto = baseResponse.data
                if (baseResponse.success && responseDto != null) {
                    val updatedSensor = responseDto.toDomain()
                    cachedDeviceSensors[deviceId]?.let { currentSensors ->
                        cachedDeviceSensors[deviceId] = currentSensors.map {
                            if (it.id == updatedSensor.id) updatedSensor else it
                        }
                    }
                    Resource.Success(updatedSensor)
                } else {
                    Resource.Error(
                        NetworkError.ApiMessage(
                            baseResponse.message ?: "Gagal mengubah sensor"
                        )
                    )
                }
            }

            is Resource.Error -> Resource.Error(result.error)
            Resource.Loading -> Resource.Loading
        }
    }
}