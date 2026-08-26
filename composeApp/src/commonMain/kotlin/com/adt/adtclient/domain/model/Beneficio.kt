package com.adt.adtclient.domain.model

/**
 * Módulo "Beneficios" (spec 2026-08-24, "GestiMoto — Módulo de Beneficios")
 * — reemplaza al modelo `Servicio` más simple de la entrega anterior de esta
 * misma sesión (ver memoria del proyecto). Todo el contenido (categoría,
 * proveedor, imágenes, staff, cobertura, recomendaciones) viene de backend
 * — ningún texto específico de un beneficio se hardcodea en los Composables,
 * solo en `BeneficiosRepositoryImpl` (implementación local, TODO backend
 * real, ver ese archivo).
 */
data class Beneficio(
    val id: String,
    val categoria: String, // "vial" | "legal" | "salud" | ... (abierto, lo define backend)
    val proveedor: Proveedor,
    val titulo: String,
    // Imagen protagonista del BenefitCard en el hub — independiente de
    // `multimedia`, no tiene que ser la primera de la galería del detalle.
    val imagenCard: String,
    val descripcionCorta: String,
    val multimedia: List<MediaBeneficio>,
    // Vacío cuando el beneficio no se coordina por WhatsApp con personas
    // específicas (ej. el plan de salud) — esa sección simplemente no se
    // renderiza en el detalle.
    val staff: List<StaffBeneficio>,
    val cubre: List<CoberturaBeneficio>,
    val recomendaciones: List<RecomendacionBeneficio>
)

data class Proveedor(val nombre: String, val logoUrl: String? = null)

enum class TipoMediaBeneficio { IMAGEN, VIDEO }

data class MediaBeneficio(val tipo: TipoMediaBeneficio, val url: String)

data class StaffBeneficio(
    val nombre: String,
    val especialidad: String,
    val whatsapp: String,
    val avatarUrl: String? = null
)

data class CoberturaBeneficio(val icono: String, val texto: String)

data class RecomendacionBeneficio(val icono: String, val titulo: String, val texto: String)
