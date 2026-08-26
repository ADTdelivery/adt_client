package com.adt.adtclient.sell.data.remote.dto

import com.squareup.moshi.Json

data class GetExpedientesRequestDto(
    @Json(name = "asesora_id")
    val asesoraId: Int
)

data class GetExpedientesResponseDto(
    @Json(name = "jsonrpc")
    val jsonrpc: String?,
    @Json(name = "id")
    val id: Int?,
    @Json(name = "result")
    val result: GetExpedientesResultDto?
)

data class GetExpedientesResultDto(
    @Json(name = "success")
    val success: Boolean,
    @Json(name = "data")
    val data: List<ExpedienteDto>?
)

data class ExpedienteDto(
    @Json(name = "id")
    val id: Int,
    @Json(name = "state")
    val state: String,
    @Json(name = "cliente_id")
    val clienteId: ClienteDto?,  // ✅ Nullable
    @Json(name = "asesora_id")
    val asesoraId: AsesoraDto?,  // ✅ Nullable
    @Json(name = "fecha")
    val fecha: String,
    @Json(name = "fecha_rechazo")
    val fechaRechazo: Any?,
    @Json(name = "motivo_rechazo")
    val motivoRechazo: Any?,
    @Json(name = "vehiculo")
    val vehiculo: String,
    @Json(name = "cliente_nationality")
    val clienteNationality: String?,
    @Json(name = "cliente_occupation")
    val clienteOccupation: String?,
    @Json(name = "foto_dni_frente_present")
    val fotoDniFrentePresent: Boolean,
    @Json(name = "foto_dni_reverso_present")
    val fotoDniReversoPresent: Boolean,
    @Json(name = "foto_ce_frente_present")
    val fotoCeFrentePresent: Boolean,
    @Json(name = "foto_ce_reverso_present")
    val fotoCeReversoPresent: Boolean,
    @Json(name = "foto_pasaporte_frente_present")
    val fotoPasaporteFrentePresent: Boolean,
    @Json(name = "foto_pasaporte_reverso_present")
    val fotoPasaporteReversoPresent: Boolean,
    @Json(name = "foto_licencia_present")
    val fotoLicenciaPresent: Boolean,
    @Json(name = "foto_vivienda_present")
    val fotoViviendaPresent: Boolean,
    @Json(name = "foto_ubicacion_actual_present")
    val fotoUbicacionActualPresent: Boolean,
    @Json(name = "foto_fachada_domicilio_present")
    val fotoFachadaDomicilioPresent: Boolean,
    @Json(name = "foto_contrato_alquiler_present")
    val fotoContratoAlquilerPresent: Boolean,
    @Json(name = "foto_ingresos_present")
    val fotoIngresosPresent: Boolean,
    @Json(name = "foto_recibo_present")
    val fotoReciboPresent: Boolean,
    @Json(name = "foto_moto_present")
    val fotoMotoPresent: Boolean,
    @Json(name = "foto_soat_present")
    val fotoSoatPresent: Boolean,
    @Json(name = "foto_tarjeta_propiedad_frente_present")
    val fotoTarjetaPropiedadFrentePresent: Boolean,
    @Json(name = "foto_tarjeta_propiedad_reverso_present")
    val fotoTarjetaPropiedadReversoPresent: Boolean,
    @Json(name = "foto_lugar_trabajo_present")
    val fotoLugarTrabajoPresent: Boolean,
    @Json(name = "foto_lugar_negocio_present")
    val fotoLugarNegocioPresent: Boolean,
    @Json(name = "foto_boletas_present")
    val fotoBoletasPresent: Boolean,
    @Json(name = "foto_estado_cuenta_present")
    val fotoEstadoCuentaPresent: Boolean,
    @Json(name = "foto_sentinel_1_present")
    val fotoSentinel1Present: Boolean,
    @Json(name = "foto_sentinel_2_present")
    val fotoSentinel2Present: Boolean,
    @Json(name = "ref_1_name")
    val ref1Name: Any?,
    @Json(name = "ref_2_name")
    val ref2Name: Any?,
    @Json(name = "ref_3_name")
    val ref3Name: Any?,
    @Json(name = "ref_4_name")
    val ref4Name: Any?,
    @Json(name = "cliente")
    val cliente: ClienteDetalladoDto?,
    @Json(name = "asesor")
    val asesor: AsesorDetalladoDto?,
    @Json(name = "missing")
    val missing: List<String>?
)

data class ClienteDto(
    @Json(name = "id")
    val id: Int,
    @Json(name = "name")
    val name: String
)

data class AsesoraDto(
    @Json(name = "id")
    val id: Int,
    @Json(name = "name")
    val name: String
)

data class ClienteDetalladoDto(
    @Json(name = "id")
    val id: Int,
    @Json(name = "name")
    val name: String,
    @Json(name = "document_number")
    val documentNumber: String?,
    @Json(name = "nationality")
    val nationality: String?,
    @Json(name = "occupation")
    val occupation: String?,
    @Json(name = "phone")
    val phone: String?,
    @Json(name = "mobile")
    val mobile: String?,
    @Json(name = "email")
    val email: String?,
    @Json(name = "street")
    val street: String?,
    @Json(name = "city")
    val city: String?,
    @Json(name = "state_id")
    val stateId: String?,
    @Json(name = "marital_status")
    val maritalStatus: String?,
    @Json(name = "children_count")
    val childrenCount: String?
)

data class AsesorDetalladoDto(
    @Json(name = "id")
    val id: Int,
    @Json(name = "name")
    val name: String,
    @Json(name = "email")
    val email: String?
)
