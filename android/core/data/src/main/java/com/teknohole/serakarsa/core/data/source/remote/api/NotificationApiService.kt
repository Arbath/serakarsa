package com.teknohole.serakarsa.core.data.source.remote.api

import com.teknohole.serakarsa.core.data.source.remote.dto.push.NotificationDto
import com.teknohole.serakarsa.core.network.model.BaseResponse
import retrofit2.Response
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.Path

interface NotificationApiService {
    @GET("user/notifications")
    suspend fun getNotifications(): Response<BaseResponse<List<NotificationDto>>>

    @PATCH("user/notification/{notif_id}/read")
    suspend fun markAsRead(
        @Path("notif_id") notificationId: String
    ): Response<BaseResponse<NotificationDto>>

    @PATCH("user/notifications/read-all")
    suspend fun markAllAsRead(): Response<BaseResponse<Unit>>

    @DELETE("user/notification/{notif_id}")
    suspend fun deleteNotification(
        @Path("notif_id") notificationId: String
    ): Response<Unit>
}