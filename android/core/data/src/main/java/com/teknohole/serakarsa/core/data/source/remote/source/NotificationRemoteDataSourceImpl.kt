package com.teknohole.serakarsa.core.data.source.remote.source

import com.teknohole.serakarsa.core.common.di.IoDispatcher
import com.teknohole.serakarsa.core.common.error.NetworkError
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.common.utils.safeApiCall
import com.teknohole.serakarsa.core.data.source.remote.api.NotificationApiService
import com.teknohole.serakarsa.core.data.source.remote.dto.push.NotificationDto
import com.teknohole.serakarsa.core.network.model.BaseResponse
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Inject

class NotificationRemoteDataSourceImpl @Inject constructor(
    private val apiService: NotificationApiService,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : NotificationRemoteDataSource {

    override suspend fun getNotifications(): Resource<BaseResponse<List<NotificationDto>>, NetworkError> =
        safeApiCall(ioDispatcher) { apiService.getNotifications() }

    override suspend fun markAsRead(
        notificationId: String
    ): Resource<BaseResponse<NotificationDto>, NetworkError> =
        safeApiCall(ioDispatcher) { apiService.markAsRead(notificationId) }

    override suspend fun markAllAsRead(): Resource<BaseResponse<Unit>, NetworkError> =
        safeApiCall(ioDispatcher) { apiService.markAllAsRead() }

    override suspend fun deleteNotification(
        notificationId: String
    ): Resource<Unit, NetworkError> =
        safeApiCall(ioDispatcher) { apiService.deleteNotification(notificationId) }
}