package com.adt.adtclient.sell.data.remote.dto

import com.squareup.moshi.Json

/**
 * Request para actualizar un expediente
 */
data class UpdateExpedienteRequestDto(
    @Json(name = "expediente_id")
    val expedienteId: Int,
    @Json(name = "vals")
    val vals: Map<String, Any>
)

/**
 * Response de actualización de expediente
 */
data class UpdateExpedienteResponseDto(
    @Json(name = "jsonrpc")
    val jsonrpc: String?,
    @Json(name = "id")
    val id: Int?,
    @Json(name = "result")
    val result: UpdateExpedienteResultDto?
)

data class UpdateExpedienteResultDto(
    @Json(name = "success")
    val success: Boolean,
    @Json(name = "data")
    val data: UpdateExpedienteDataDto?
)

data class UpdateExpedienteDataDto(
    @Json(name = "id")
    val id: Int
)
