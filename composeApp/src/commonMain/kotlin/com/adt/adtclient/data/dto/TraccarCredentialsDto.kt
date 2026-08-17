package com.adt.adtclient.data.dto

import com.adt.adtclient.domain.model.TraccarCredentials
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * `data` de `GET v1/app/traccar-credentials` (ver API-traccar-credentials.md,
 * sección 4) — credenciales del usuario Traccar del vehículo del cliente
 * logueado, con permiso únicamente sobre su propio `device_id`.
 */
@Serializable
data class TraccarCredentialsDto(
    @SerialName("traccar_url") val traccarUrl: String = "",
    @SerialName("traccar_ws_url") val traccarWsUrl: String = "",
    val email: String = "",
    val password: String = "",
    @SerialName("device_id") val deviceId: Long = 0,
    @SerialName("unique_id") val uniqueId: String = "",
    val plate: String = ""
)

fun TraccarCredentialsDto.toDomain() = TraccarCredentials(
    traccarUrl = traccarUrl,
    traccarWsUrl = traccarWsUrl,
    email = email,
    password = password,
    deviceId = deviceId,
    uniqueId = uniqueId,
    plate = plate
)
