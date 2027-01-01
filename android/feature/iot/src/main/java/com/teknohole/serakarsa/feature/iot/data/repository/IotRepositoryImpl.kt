package com.teknohole.serakarsa.feature.iot.data.repository

import com.teknohole.serakarsa.core.common.error.Error
import com.teknohole.serakarsa.core.common.error.NetworkError
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.data.mapper.toIotDeviceSensorData
import com.teknohole.serakarsa.core.domain.model.iot.IotDeviceSensorData
import com.teknohole.serakarsa.core.domain.model.iot.IotSensorModel
import com.teknohole.serakarsa.feature.iot.data.mapper.toDomain
import com.teknohole.serakarsa.feature.iot.data.mapper.toDto
import com.teknohole.serakarsa.feature.iot.data.source.remote.source.IotRemoteDataSource
import com.teknohole.serakarsa.feature.iot.domain.model.IotRelaysSchedule
import com.teknohole.serakarsa.feature.iot.domain.model.request.AddScheduleDeviceRelaysRequest
import com.teknohole.serakarsa.feature.iot.domain.model.request.UpdateScheduleDeviceRelaysRequest
import com.teknohole.serakarsa.feature.iot.domain.repository.IotRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class IotRepositoryImpl @Inject constructor(
    private val remoteDataSource: IotRemoteDataSource
) : IotRepository {
    private val cachedSchedules = mutableMapOf<String, List<IotRelaysSchedule>>()

    override suspend fun getScheduleDeviceRelaysByDeviceId(
        forceRefresh: Boolean,
        id: String
    ): Resource<List<IotRelaysSchedule>, Error> {
        if (!forceRefresh && cachedSchedules.contains(id)) {
            return Resource.Success(cachedSchedules[id]!!)
        }

        return when (val result = remoteDataSource.getScheduleDeviceRelaysByDeviceId(id)) {
            is Resource.Success -> {
                val baseResponse = result.data
                val responseDto = baseResponse.data?.sortedByDescending { it.createdAt }
                if (baseResponse.success && responseDto != null) {
                    val schedules = responseDto.map { it.toDomain() }
                    cachedSchedules[id] = schedules
                    Resource.Success(schedules)
                } else {
                    Resource.Error(
                        NetworkError.ApiMessage(
                            baseResponse.message ?: "Gagal memuat jadwal"
                        )
                    )
                }
            }

            is Resource.Error -> Resource.Error(result.error)
            Resource.Loading -> Resource.Loading
        }
    }

    override fun getScheduleDeviceRelaysById(
        id: String,
        deviceId: String
    ): Resource<IotRelaysSchedule, Error> {
        cachedSchedules[deviceId]?.let { schedules ->
            schedules.forEach {
                if (it.id == id)
                    return Resource.Success(it)
            }
        }
        return Resource.Error(NetworkError.ApiMessage("Jadwal tidak ditemukan"))
    }

    override suspend fun addScheduleDeviceRelaysByDeviceId(
        id: String,
        request: AddScheduleDeviceRelaysRequest
    ): Resource<IotRelaysSchedule, Error> {
        return when (val result =
            remoteDataSource.addScheduleDeviceRelaysByDeviceId(id, request.toDto())) {
            is Resource.Success -> {
                val baseResponse = result.data
                val responseDto = baseResponse.data
                if (baseResponse.success && responseDto != null) {
                    val newSchedule = responseDto.toDomain()
                    cachedSchedules[id].let { schedules ->
                        if (schedules == null)
                            cachedSchedules[id] = listOf(newSchedule)
                        else
                            cachedSchedules[id] = schedules + newSchedule
                    }
                    Resource.Success(newSchedule)
                } else {
                    Resource.Error(
                        NetworkError.ApiMessage(
                            baseResponse.message ?: "Gagal menambahkan jadwal"
                        )
                    )
                }
            }

            is Resource.Error -> Resource.Error(result.error)
            Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun updateScheduleDeviceRelaysByDeviceId(
        deviceId: String,
        id: String,
        request: UpdateScheduleDeviceRelaysRequest
    ): Resource<IotRelaysSchedule, Error> {
        return when (val result =
            remoteDataSource.updateScheduleDeviceRelaysByDeviceId(deviceId, id, request.toDto())) {
            is Resource.Success -> {
                val baseResponse = result.data
                val responseDto = baseResponse.data
                if (baseResponse.success && responseDto != null) {
                    val updatedSchedule = responseDto.toDomain()
                    cachedSchedules[deviceId]?.let { schedules ->
                        cachedSchedules[deviceId] = schedules.map {
                            if (it.id == updatedSchedule.id) updatedSchedule else it
                        }
                    }
                    Resource.Success(updatedSchedule)
                } else {
                    Resource.Error(
                        NetworkError.ApiMessage(
                            baseResponse.message ?: "Gagal mengubah jadwal"
                        )
                    )
                }
            }

            is Resource.Error -> Resource.Error(result.error)
            Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun deleteScheduleDeviceRelaysByDeviceId(
        deviceId: String,
        id: String
    ): Resource<Unit, Error> {
        return when (val result =
            remoteDataSource.deleteScheduleDeviceRelaysByDeviceId(deviceId = deviceId, id = id)) {
            is Resource.Success -> {
                cachedSchedules[deviceId]?.let { schedules ->
                    cachedSchedules[deviceId] = schedules.filter { it.id != id }
                }
                Resource.Success(Unit)
            }

            is Resource.Error -> Resource.Error(result.error)
            Resource.Loading -> Resource.Loading
        }
    }

    override fun clearScheduleCache(deviceId: String) {
        cachedSchedules.remove(deviceId)
    }

    override fun streamDeviceSensorResponse(
        deviceId: String,
        sensorId: String,
        sensorModel: IotSensorModel
    ): Flow<Resource<IotDeviceSensorData, Error>> {
        return remoteDataSource.streamDeviceSensorResponse(deviceId, sensorId).map { result ->
            when (result) {
                is Resource.Success -> {
                    val event = result.data
                    val sensorData = event.data.toIotDeviceSensorData(model = sensorModel)
                    if (sensorData == null)
                        Resource.Error(NetworkError.ApiMessage("Format data telemetry tidak valid"))
                    else
                        Resource.Success(sensorData)
                }

                is Resource.Error -> Resource.Error(result.error)
                Resource.Loading -> Resource.Loading
            }
        }

    }


}