package com.adt.adtclient.domain.model

data class AppVersion(
    val latestVersion: String,
    val minimumVersion: String,
    val updateRequired: Boolean,
    val updateAvailable: Boolean,
    val updateMessage: String?,
    val androidStoreUrl: String?,
    val iosStoreUrl: String?,
    val maintenanceMode: Boolean,
    val maintenanceMessage: String?
)
