package com.adt.adtclient.domain.model

/**
 * Item de contenido configurable desde Odoo (HU-014, ver
 * context/API-content-items.md) — usado para carruseles/banners genéricos
 * (ej. "Mi Vehículo") sin programar pantalla nueva por cada caso: se
 * agregan/editan items desde Odoo y la app los renderiza dinámicamente
 * según [type].
 */
data class ContentItem(
    val id: String,
    val section: String,
    val title: String,
    val subtitle: String?,
    val description: String?,
    val icon: String?,
    val imageUrl: String?,
    val type: ContentItemType,
    val phone: String?,
    val linkUrl: String?,
    val deepLink: String?,
    val buttonLabel: String?,
    val buttonColor: String?,
    // Link ya armado por el backend (ej. WhatsApp con `phone` + `buttonLabel`
    // como mensaje pre-cargado) — cuando viene, se prioriza sobre armar el
    // link a mano a partir de `phone`/`type`. `null` en items que Odoo
    // todavía no regeneró con este campo (agregado 2026-08-16).
    val actionUrl: String?,
    val sequence: Int
)

enum class ContentItemType {
    IMAGE, TEXT, PHONE, WHATSAPP, LINK, DEEP_LINK, BUTTON
}
