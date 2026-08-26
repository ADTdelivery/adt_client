package com.adt.adtclient.sell.data.remote.dto

import com.squareup.moshi.Json

// Request para crear expediente
data class CreateExpedienteRequestDto(
    val vals: ExpedienteValsDto
)

data class ExpedienteValsDto(
    // Datos básicos
    @Json(name = "cliente_id")
    val clienteId: Int,
    val vehiculo: String,
    @Json(name = "asesora_id")
    val asesoraId: Int,
    val state: String = "por_revisar",

    // 1. Documentos de Identidad - Peruanos
    @Json(name = "foto_dni_frente")
    val fotoDniFrente: String? = null,
    @Json(name = "foto_dni_reverso")
    val fotoDniReverso: String? = null,

    // 1. Documentos de Identidad - Extranjeros
    @Json(name = "foto_ce_frente")
    val fotoCeFrente: String? = null,
    @Json(name = "foto_ce_reverso")
    val fotoCeReverso: String? = null,
    @Json(name = "foto_pasaporte_frente")
    val fotoPasaporteFrente: String? = null,
    @Json(name = "foto_pasaporte_reverso")
    val fotoPasaporteReverso: String? = null,

    // 1. Documentos adicionales (siempre requeridos)
    @Json(name = "foto_licencia")
    val fotoLicencia: String? = null,
    @Json(name = "foto_recibo")
    val fotoRecibo: String? = null,

    // 2. Información Sentinel
    @Json(name = "foto_sentinel_1")
    val fotoSentinel1: String? = null,
    @Json(name = "foto_sentinel_2")
    val fotoSentinel2: String? = null,

    // 3. Ingresos de Trabajo - MOTOTAXISTA
    @Json(name = "foto_moto")
    val fotoMoto: String? = null,
    @Json(name = "foto_soat")
    val fotoSoat: String? = null,
    @Json(name = "foto_tarjeta_propiedad_frente")
    val fotoTarjetaPropiedadFrente: String? = null,
    @Json(name = "foto_tarjeta_propiedad_reverso")
    val fotoTarjetaPropiedadReverso: String? = null,
    @Json(name = "ganancia_diaria_mensual")
    val gananciaDiariaMensual: String? = null,
    @Json(name = "tiempo_trabajando")
    val tiempoTrabajando: String? = null,
    @Json(name = "moto_empresa")
    val motoEmpresa: String? = null,
    @Json(name = "moto_propiedad")
    val motoPropiedad: String? = null, // "propia" o "alquilada"

    // 3. Ingresos de Trabajo - NO MOTOTAXISTA
    @Json(name = "foto_lugar_trabajo")
    val fotoLugarTrabajo: String? = null,
    @Json(name = "foto_lugar_negocio")
    val fotoLugarNegocio: String? = null,
    @Json(name = "foto_boletas")
    val fotoBoletas: String? = null,
    @Json(name = "foto_estado_cuenta")
    val fotoEstadoCuenta: String? = null,
    @Json(name = "ganancia_diaria_mensual_no")
    val gananciaDiariaMensualNo: String? = null,
    @Json(name = "tiempo_trabajando_no")
    val tiempoTrabajandoNo: String? = null,

    // 4. Ubicación y Vivienda
    @Json(name = "foto_ubicacion_actual")
    val fotoUbicacionActual: String? = null,
    @Json(name = "foto_fachada_domicilio")
    val fotoFachadaDomicilio: String? = null,
    @Json(name = "tipo_vivienda")
    val tipoVivienda: String? = null, // "alquilada", "propia", "familiar"
    @Json(name = "propietario_contacto")
    val propietarioContacto: String? = null,
    @Json(name = "tiempo_viviendo")
    val tiempoViviendo: String? = null,
    @Json(name = "foto_contrato_alquiler")
    val fotoContratoAlquiler: String? = null,

    // 5. Referencias Personales (2-4)
    @Json(name = "ref_1_name")
    val ref1Name: String? = null,
    @Json(name = "ref_1_phone")
    val ref1Phone: String? = null,
    @Json(name = "ref_1_vinculo")
    val ref1Vinculo: String? = null,

    @Json(name = "ref_2_name")
    val ref2Name: String? = null,
    @Json(name = "ref_2_phone")
    val ref2Phone: String? = null,
    @Json(name = "ref_2_vinculo")
    val ref2Vinculo: String? = null,

    @Json(name = "ref_3_name")
    val ref3Name: String? = null,
    @Json(name = "ref_3_phone")
    val ref3Phone: String? = null,
    @Json(name = "ref_3_vinculo")
    val ref3Vinculo: String? = null,

    @Json(name = "ref_4_name")
    val ref4Name: String? = null,
    @Json(name = "ref_4_phone")
    val ref4Phone: String? = null,
    @Json(name = "ref_4_vinculo")
    val ref4Vinculo: String? = null
)

// Response
data class CreateExpedienteResponseDto(
    val jsonrpc: String? = null,
    val id: Any? = null,
    val result: CreateExpedienteResultDto
)

data class CreateExpedienteResultDto(
    val success: Boolean,
    val data: CreateExpedienteDataDto? = null,
    val error: Any? = null,
    val message: String? = null
)

data class CreateExpedienteDataDto(
    val id: Int
)
