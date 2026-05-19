package com.adt.adtclient.data.dto

import com.adt.adtclient.domain.model.Papeleta
import kotlinx.serialization.Serializable

@Serializable
data class PapeletasResponseDto(
    val data: PapeletasDataDto? = null,
    val success: Boolean = true,
    val statusCode: Int = 200,
    val message: String? = null
)

@Serializable
data class PapeletasDataDto(
    val idVehiculo: Long = 0,
    val placa: String = "",
    val totalPapeletas: Int = 0,
    val papeletas: List<PapeletaDto> = emptyList()
)

@Serializable
data class PapeletaDto(
    val id: Long = 0,
    val numeroPapeleta: String = "",
    val fechaPapeleta: String = "",
    val monto: Double = 0.0,
    val idVehiculo: Long = 0,
    val fotosCount: Int = 0,
    val fotoUrls: List<String> = emptyList()
)

fun PapeletaDto.toDomain() = Papeleta(
    id = id,
    numero = numeroPapeleta,
    fecha = fechaPapeleta,
    monto = monto,
    vehicleId = idVehiculo,
    fotosCount = fotosCount,
    fotoUrls = fotoUrls
)

@Serializable
data class RegisterPapeletaRequest(
    val numeroPapeleta: String,
    val fechaPapeleta: String,
    val monto: Double,
    val idVehiculo: Long,
    val fotos: List<String> = emptyList()
)

@Serializable
data class RegisterPapeletaResponse(
    val success: Boolean = true,
    val statusCode: Int = 200,
    val message: String? = null,
    val data: PapeletaDto? = null
)

