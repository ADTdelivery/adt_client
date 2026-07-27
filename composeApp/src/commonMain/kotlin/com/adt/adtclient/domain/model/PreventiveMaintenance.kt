package com.adt.adtclient.domain.model

data class PendingMaintenanceItem(
    val vehicleRuleStateId: Int,
    val vehicleId: Int,
    val placa: String,
    val reglaId: Int,
    val reglaNombre: String,
    val umbralOrden: Int,
    val umbralKm: Double?,
    val fechaDisparo: String?,
    val estado: MaintenanceCampanaEstado,
    val campanaId: Int?,
    val esOferta: Boolean,
    val ofertaTitulo: String?,
    val ofertaDescripcion: String? = null,
    val ofertaPrecio: Double? = null,
    val ofertaMoneda: String? = null,
    val ofertaDiasDuracion: Int? = null,
    val ofertaWspLink: String?,
    val ofertaImagenesUrls: List<String> = emptyList()
)

data class MaintenanceOrigin(
    val id: Int,
    val nombre: String,
    val codigo: String?
)

data class MaintenanceAtencionResult(
    val ordenAtencionId: Int,
    val vehicleId: Int,
    val placa: String,
    val reglaId: Int,
    val reglaNombre: String,
    val origen: String,
    val fechaAtencion: String
)

enum class MaintenanceCampanaEstado { CAMPANA_ACTIVA, CAMPANA_FINALIZADA }
