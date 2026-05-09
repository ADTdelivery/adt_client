package com.adt.adtclient.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RegisterFcmRequest(
    @SerialName("fcm_token")
    val fcmToken: String,
    val platform: String,
    @SerialName("device_info")
    val deviceInfo: DeviceInfoDto
)

@Serializable
data class DeviceInfoDto(
    @SerialName("device_id")
    val deviceId: String,
    @SerialName("device_name")
    val deviceName: String,
    @SerialName("device_os")
    val deviceOs: String,
    @SerialName("app_version")
    val appVersion: String
)
