package com.adt.adtclient.domain.model

/**
 * Módulo "Beneficios" (spec 3.13) — 3 servicios fijos con contacto directo
 * por WhatsApp (Abogados/Grúa 24h/Auxilio mecánico), no un catálogo abierto
 * de comercios. El modelo calca el sugerido por la spec para que un backend
 * real (`GET /v1/beneficios` o como se llame — no existe todavía, ver
 * `ServiciosRepositoryImpl`) pueda alimentarlo sin cambiar la UI.
 */
data class Servicio(
    val id: String,
    val tipo: TipoServicio,
    val nombre: String,
    val descripcionCorta: String,
    val descripcionLarga: String,
    val badge: String? = null,
    val imagenes: List<String>,
    val whatsappNumero: String,
    val whatsappMensaje: String,
    val telefonoEmergencia: String,
    val recomendaciones: List<Recomendacion>,
    val casosReales: List<CasoReal>
)

enum class TipoServicio { ABOGADOS, GRUA, AUXILIO_MECANICO }

data class Recomendacion(val icono: String, val titulo: String, val texto: String)

data class CasoReal(val nombre: String, val distrito: String, val texto: String, val imagenUrl: String? = null)
