package com.adt.adtclient.data.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class MaintenanceLineDto(
    val id: Long,
    val km_objetivo: Int,
    val realizado: Boolean,
    val attachment_ids: List<Long> = emptyList(),
    val fecha_inicio: String? = null,
    val fecha_fin: String? = null
)

@Serializable
data class MaintenanceLinesResponse(
    val success: Boolean = true,
    val statusCode: Int = 200,
    val message: String = "",
    val data: List<MaintenanceLineDto>? = null
)

@Serializable
data class CreateMaintenanceRequest(
    val vehicle_id: Long,
    val km_objetivo: Int,
    val realizado: Boolean = false,
    val attachment_ids: List<Long> = emptyList(),
    val fecha_inicio: String? = null,
    val fecha_fin: String? = null
)

@Serializable
data class CreateMaintenanceResponse(
    val success: Boolean = true,
    val statusCode: Int = 200,
    val message: String = "",
    val data: JsonElement? = null
)
