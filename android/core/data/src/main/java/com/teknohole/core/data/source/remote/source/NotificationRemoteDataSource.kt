package com.teknohole.core.data.source.remote.source

import com.teknohole.core.common.error.NetworkError
import com.teknohole.core.common.result.Resource
import com.teknohole.core.data.source.remote.dto.push.NotificationDto
import com.teknohole.network.model.BaseResponse

interface NotificationRemoteDataSource {
    suspend fun getNotifications(): Resource<BaseResponse<List<NotificationDto>>, NetworkError>

    suspend fun markAsRead(
        notificationId: String
    ): Resource<BaseResponse<NotificationDto>, NetworkError>

    suspend fun markAllAsRead(): Resource<BaseResponse<Unit>, NetworkError>

    suspend fun deleteNotification(
        notificationId: String
    ): Resource<Unit, NetworkError>
}