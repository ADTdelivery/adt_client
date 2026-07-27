package com.adt.adtclient.data.dto

import com.adt.adtclient.domain.model.MaintenanceAtencionResult
import com.adt.adtclient.domain.model.MaintenanceCampanaEstado
import com.adt.adtclient.domain.model.MaintenanceOrigin
import com.adt.adtclient.domain.model.PendingMaintenanceItem
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PendingMaintenanceDto(
    @SerialName("vehicle_rule_state_id") val vehicleRuleStateId: Int = 0,
    @SerialName("vehicle_id") val vehicleId: Int = 0,
    val placa: String = "",
    @SerialName("regla_id") val reglaId: Int = 0,
    @SerialName("regla_nombre") val reglaNombre: String = "",
    @SerialName("umbral_orden") val umbralOrden: Int = 0,
    @SerialName("umbral_km") val umbralKm: Double? = null,
    @SerialName("fecha_disparo") val fechaDisparo: String? = null,
    val estado: String = "",
    @SerialName("campana_id") val campanaId: Int? = null,
    @SerialName("es_oferta") val esOferta: Boolean = false,
    @SerialName("oferta_titulo") val ofertaTitulo: String? = null,
    @SerialName("oferta_descripcion") val ofertaDescripcion: String? = null,
    @SerialName("oferta_precio") val ofertaPrecio: Double? = null,
    @SerialName("oferta_moneda") val ofertaMoneda: String? = null,
    @SerialName("oferta_dias_duracion") val ofertaDiasDuracion: Int? = null,
    @SerialName("oferta_wsp_link") val ofertaWspLink: String? = null,
    @SerialName("oferta_imagenes_urls") val ofertaImagenesUrls: List<String> = emptyList()
)

@Serializable
data class MaintenanceOrigenDto(
    val id: Int = 0,
    val nombre: String = "",
    val codigo: String? = null
)

@Serializable
data class MaintenanceAtencionRequest(
    val plate: String,
    @SerialName("regla_id") val reglaId: Int,
    @SerialName("origen_id") val origenId: Int,
    val observaciones: String? = null,
    @SerialName("km_atencion") val kmAtencion: Double? = null,
    @SerialName("fecha_atencion") val fechaAtencion: String? = null
)

@Serializable
data class MaintenanceAtencionResponseDto(
    @SerialName("orden_atencion_id") val ordenAtencionId: Int = 0,
    @SerialName("vehicle_id") val vehicleId: Int = 0,
    val placa: String = "",
    @SerialName("regla_id") val reglaId: Int = 0,
    @SerialName("regla_nombre") val reglaNombre: String = "",
    val origen: String = "",
    @SerialName("fecha_atencion") val fechaAtencion: String = ""
)

fun PendingMaintenanceDto.toDomain() = PendingMaintenanceItem(
    vehicleRuleStateId = vehicleRuleStateId,
    vehicleId = vehicleId,
    placa = placa,
    reglaId = reglaId,
    reglaNombre = reglaNombre,
    umbralOrden = umbralOrden,
    umbralKm = umbralKm,
    fechaDisparo = fechaDisparo,
    estado = try {
        MaintenanceCampanaEstado.valueOf(estado.uppercase())
    } catch (_: Exception) {
        MaintenanceCampanaEstado.CAMPANA_FINALIZADA
    },
    campanaId = campanaId,
    esOferta = esOferta,
    ofertaTitulo = ofertaTitulo,
    ofertaDescripcion = ofertaDescripcion,
    ofertaPrecio = ofertaPrecio,
    ofertaMoneda = ofertaMoneda,
    ofertaDiasDuracion = ofertaDiasDuracion,
    ofertaWspLink = ofertaWspLink,
    ofertaImagenesUrls = ofertaImagenesUrls
)

fun MaintenanceOrigenDto.toDomain() = MaintenanceOrigin(
    id = id,
    nombre = nombre,
    codigo = codigo
)

fun MaintenanceAtencionResponseDto.toDomain() = MaintenanceAtencionResult(
    ordenAtencionId = ordenAtencionId,
    vehicleId = vehicleId,
    placa = placa,
    reglaId = reglaId,
    reglaNombre = reglaNombre,
    origen = origen,
    fechaAtencion = fechaAtencion
)
