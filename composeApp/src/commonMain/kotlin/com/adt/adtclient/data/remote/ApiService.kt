package com.adt.adtclient.data.remote

import com.adt.adtclient.core.network.ApiResponse
import com.adt.adtclient.core.network.NetworkConstants
import com.adt.adtclient.data.dto.*
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.serialization.Serializable

class ApiService(private val httpClient: HttpClient) {

    suspend fun login(plate: String): JsonRpcResponse<LoginApiResult> {
        return httpClient.post(NetworkConstants.LOGIN) {
            contentType(ContentType.Application.Json)
            setBody(LoginRequest(plate = plate))
        }.body()
    }

    suspend fun getAppVersion(): ApiResponse<AppVersionDto> {
        return httpClient.get(NetworkConstants.APP_VERSION).body()
    }

    suspend fun getLoanByPlate(plate: String): ApiResponse<LoanResponseDto> {
        return httpClient.get(NetworkConstants.LOANS) {
            parameter("plate", plate)
        }.body()
    }

    suspend fun getDocuments(plate: String): ApiResponse<DocumentsResponseDto> {
        return httpClient.get(NetworkConstants.DOCUMENTS) {
            parameter("plate", plate)
        }.body()
    }

    suspend fun getNotifications(
        page: Int = 1,
        pageSize: Int = 20,
        unreadOnly: Boolean = false
    ): ApiResponse<NotificationsResponseDto> {
        return httpClient.get(NetworkConstants.NOTIFICATIONS) {
            parameter("page", page)
            parameter("pageSize", pageSize)
            parameter("unreadOnly", unreadOnly)
        }.body()
    }

    suspend fun markNotificationRead(notificationId: String): ApiResponse<Unit> {
        return httpClient.post("${NetworkConstants.NOTIFICATIONS}/$notificationId/read").body()
    }

    suspend fun getPromotions(
        page: Int = 1,
        pageSize: Int = 20
    ): ApiResponse<PromotionsResponseDto> {
        return httpClient.get(NetworkConstants.PROMOTIONS) {
            parameter("page", page)
            parameter("pageSize", pageSize.coerceAtMost(50))
        }.body()
    }

    suspend fun logout(plate: String, deviceId: String): ApiResponse<Unit> {
        return httpClient.post(NetworkConstants.LOGOUT) {
            contentType(ContentType.Application.Json)
            setBody(LogoutRequest(plate = plate, deviceId = deviceId))
        }.body()
    }
}

@Serializable
data class LogoutRequest(
    val plate: String,
    val deviceId: String
)
