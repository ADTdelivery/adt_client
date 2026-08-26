package com.adt.adtclient.sell.data.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * Request para registrar el token FCM del dispositivo
 */
@JsonClass(generateAdapter = true)
data class UpdateFcmTokenRequestDto(
    @Json(name = "fcm_token")
    val fcmToken: String,
    val platform: String = "android", // android, ios, web
    @Json(name = "device_info")
    val deviceInfo: DeviceInfoDto
)

/**
 * Response del servidor al registrar el token FCM
 */
@JsonClass(generateAdapter = true)
data class UpdateFcmTokenResponseDto(
    val success: Boolean,
    val message: String? = null,
    @Json(name = "device_id")
    val deviceId: Int? = null,
    val error: String? = null
)
