package com.adt.adtclient.sell.data.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class TokenCreateRequestDto(
    val db: String,
    val login: String,
    val password: String,
    @Json(name = "device_info")
    val deviceInfo: DeviceInfoDto,
    @Json(name = "days_valid")
    val daysValid: Int = 30
)

@JsonClass(generateAdapter = true)
data class DeviceInfoDto(
    @Json(name = "device_id")
    val deviceId: String,
    @Json(name = "device_name")
    val deviceName: String,
    @Json(name = "device_os")
    val deviceOs: String,
    @Json(name = "app_version")
    val appVersion: String
)
