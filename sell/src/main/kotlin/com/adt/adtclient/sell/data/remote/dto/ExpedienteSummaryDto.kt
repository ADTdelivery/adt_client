package com.adt.adtclient.sell.data.remote.dto

import com.squareup.moshi.Json

/**
 * Request para obtener resumen de expedientes por asesora
 */
data class ExpedienteSummaryRequestDto(
    @Json(name = "asesora_id")
    val asesoraId: Int
)

/**
 * Response del summary
 */
data class ExpedienteSummaryResponseDto(
    @Json(name = "jsonrpc")
    val jsonrpc: String?,
    @Json(name = "id")
    val id: Int?,
    @Json(name = "result")
    val result: ExpedienteSummaryResultDto?
)

data class ExpedienteSummaryResultDto(
    @Json(name = "success")
    val success: Boolean,
    @Json(name = "data")
    val data: List<ExpedienteSummaryDataDto>?
)

data class ExpedienteSummaryDataDto(
    @Json(name = "meta")
    val meta: ExpedienteMetaDto,
    @Json(name = "identity")
    val identity: Map<String, Any>?,
    @Json(name = "licencia")
    val licencia: DocumentStatusDto?,
    @Json(name = "recibo")
    val recibo: DocumentStatusDto?,
    @Json(name = "sentinel")
    val sentinel: Map<String, Any>?,
    @Json(name = "ingresos")
    val ingresos: IngresosDto?,
    @Json(name = "vivienda")
    val vivienda: ViviendaDto?,
    @Json(name = "referencias")
    val referencias: ReferenciasDto?,
    @Json(name = "progress")
    val progress: Int
)

data class ExpedienteMetaDto(
    @Json(name = "expediente_id")
    val expedienteId: Int,
    @Json(name = "state")
    val state: String,
    @Json(name = "fecha")
    val fecha: String,
    @Json(name = "cliente")
    val cliente: ClienteSummaryDto,
    @Json(name = "asesora")
    val asesoraSummaryDto: AsesoraSummaryDto
)

data class ClienteSummaryDto(
    @Json(name = "id")
    val id: Int,
    @Json(name = "nombre_completo")
    val nombreCompleto: String,
    @Json(name = "phone")
    val phone: String?,
    @Json(name = "mobile")
    val mobile: String?,
    @Json(name = "nacionalidad")
    val nacionalidad: String?,
    @Json(name = "nacionalidad_label")
    val nacionalidadLabel: String?,
    @Json(name = "ocupacion")
    val ocupacion: String?,
    @Json(name = "ocupacion_label")
    val ocupacionLabel: String?,
    @Json(name = "numero_documento")
    val numeroDocumento: String?,
    @Json(name = "estado_civil")
    val estadoCivil: String?,
    @Json(name = "estado_civil_label")
    val estadoCivilLabel: String?,
    @Json(name = "numero_hijos")
    val numeroHijos: String?,
    @Json(name = "correo_electronico")
    val correoElectronico: String?,
    @Json(name = "direccion_domicilio")
    val direccionDomicilio: String?,
    @Json(name = "ciudad_distrito")
    val ciudadDistrito: String?,
    @Json(name = "departamento_provincia")
    val departamentoProvincia: String?
)

data class AsesoraSummaryDto(
    @Json(name = "id")
    val id: Int,
    @Json(name = "nombre")
    val nombre: String,
    @Json(name = "email")
    val email: String?
)

data class DocumentStatusDto(
    @Json(name = "present")
    val present: Boolean,
    @Json(name = "state")
    val state: String,
    @Json(name = "obs")
    val obs: String?
)

data class IngresosDto(
    @Json(name = "vehiculo")
    val vehiculo: VehiculoValueDto?,
    // Documentos mototaxista
    @Json(name = "foto_moto")
    val fotoMoto: DocumentStatusDto?,
    @Json(name = "foto_soat")
    val fotoSoat: DocumentStatusDto?,
    @Json(name = "foto_tarjeta_frente")
    val fotoTarjetaFrente: DocumentStatusDto?,
    @Json(name = "foto_tarjeta_reverso")
    val fotoTarjetaReverso: DocumentStatusDto?,
    // Campos mototaxista
    @Json(name = "ganancia_diaria_mensual")
    val gananciaDiariaMensual: FieldValueDto?,
    @Json(name = "tiempo_trabajando")
    val tiempoTrabajando: FieldValueDto?,
    @Json(name = "moto_empresa")
    val motoEmpresa: FieldValueDto?,
    @Json(name = "moto_propiedad")
    val motoPropiedad: FieldValueLabelDto?,
    // Documentos no mototaxista
    @Json(name = "foto_lugar_trabajo")
    val fotoLugarTrabajo: DocumentStatusDto?,
    @Json(name = "foto_lugar_negocio")
    val fotoLugarNegocio: DocumentStatusDto?,
    @Json(name = "foto_boletas")
    val fotoBoletas: DocumentStatusDto?,
    @Json(name = "foto_estado_cuenta")
    val fotoEstadoCuenta: DocumentStatusDto?,
    // Campos no mototaxista
    @Json(name = "ganancia_diaria_mensual_no")
    val gananciaDiariaMensualNo: FieldValueDto?,
    @Json(name = "tiempo_trabajando_no")
    val tiempoTrabajandoNo: FieldValueDto?
)

data class ViviendaDto(
    @Json(name = "foto_ubicacion_actual")
    val fotoUbicacionActual: DocumentStatusDto?,
    @Json(name = "foto_fachada_domicilio")
    val fotoFachadaDomicilio: DocumentStatusDto?,
    @Json(name = "tipo_vivienda")
    val tipoVivienda: FieldValueLabelDto?,
    @Json(name = "tiempo_viviendo")
    val tiempoViviendo: FieldValueDto?,
    @Json(name = "propietario_contacto")
    val propietarioContacto: FieldValueDto?,
    @Json(name = "foto_contrato_alquiler")
    val fotoContratoAlquiler: DocumentStatusDto?
)

data class ReferenciasDto(
    @Json(name = "ref_1")
    val ref1: ReferenciaDto?,
    @Json(name = "ref_2")
    val ref2: ReferenciaDto?,
    @Json(name = "ref_3")
    val ref3: ReferenciaDto?,
    @Json(name = "ref_4")
    val ref4: ReferenciaDto?,
    @Json(name = "estado_referencias")
    val estadoReferencias: FieldValueDto?,
    @Json(name = "obs_referencias")
    val obsReferencias: FieldValueDto?
)

data class ReferenciaDto(
    @Json(name = "name")
    val name: Any?,
    @Json(name = "phone")
    val phone: Any?,
    @Json(name = "vinculo")
    val vinculo: Any?,
    @Json(name = "vinculo_label")
    val vinculoLabel: String?
)

data class VehiculoValueDto(
    @Json(name = "value")
    val value: String?,
    @Json(name = "label")
    val label: String?
)

data class FieldValueDto(
    @Json(name = "value")
    val value: Any?
)

data class FieldValueLabelDto(
    @Json(name = "value")
    val value: Any?,
    @Json(name = "label")
    val label: String?
)
