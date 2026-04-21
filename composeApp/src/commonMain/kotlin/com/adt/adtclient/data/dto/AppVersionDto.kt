package com.adt.adtclient.data.dto

import com.adt.adtclient.domain.model.AppVersion
import kotlinx.serialization.Serializable

@Serializable
data class AppVersionDto(
    val latestVersion: String = "",
    val minimumVersion: String = "",
    val updateRequired: Boolean = false,
    val updateAvailable: Boolean = false,
    val updateMessage: String? = null,
    val storeUrl: StoreUrlDto? = null,
    val maintenanceMode: Boolean = false,
    val maintenanceMessage: String? = null
)

@Serializable
data class StoreUrlDto(
    val android: String? = null,
    val ios: String? = null
)

fun AppVersionDto.toDomain() = AppVersion(
    latestVersion = latestVersion,
    minimumVersion = minimumVersion,
    updateRequired = updateRequired,
    updateAvailable = updateAvailable,
    updateMessage = updateMessage,
    androidStoreUrl = storeUrl?.android,
    iosStoreUrl = storeUrl?.ios,
    maintenanceMode = maintenanceMode,
    maintenanceMessage = maintenanceMessage
)
