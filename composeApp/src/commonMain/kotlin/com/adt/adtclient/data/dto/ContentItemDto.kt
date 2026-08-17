package com.adt.adtclient.data.dto

import com.adt.adtclient.domain.model.ContentItem
import com.adt.adtclient.domain.model.ContentItemType
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

/**
 * `data` de `GET v1/content-items` (ver context/API-content-items.md,
 * sección 2) — la respuesta envuelve la lista bajo `items`, no es un array
 * plano directo.
 */
@Serializable
data class ContentItemsDataDto(
    val items: List<ContentItemDto> = emptyList()
)

@Serializable
data class ContentItemDto(
    val id: String = "",
    val section: String = "",
    val title: String = "",
    val subtitle: String? = null,
    val description: String? = null,
    val icon: String? = null,
    @SerialName("imageUrl") val imageUrl: String? = null,
    @SerialName("itemType") val itemType: String = "",
    val phone: String? = null,
    @SerialName("linkUrl") val linkUrl: String? = null,
    @SerialName("deepLink") val deepLink: String? = null,
    @SerialName("buttonLabel") val buttonLabel: String? = null,
    @SerialName("buttonColor") val buttonColor: String? = null,
    // Agregado 2026-08-16: link ya armado y listo para abrir (ej. WhatsApp
    // con `phone` + `buttonLabel` codificados como texto pre-cargado,
    // "https://wa.me/<phone>?text=..."). Cuando viene, se prioriza sobre
    // armar el link a mano a partir de `phone`/`itemType` — ver
    // ContentItemsCarousel.handleContentItemClick. `null` en items viejos
    // que Odoo todavía no regeneró con este campo.
    @SerialName("actionUrl") val actionUrl: String? = null,
    // JSON libre (extra_data en Odoo) — no hay forma de tipar de antemano lo
    // que un admin va a cargar ahí, se guarda crudo por si alguna pantalla
    // lo necesita a futuro; hoy ninguna lo consume.
    val extra: JsonElement? = null,
    val sequence: Int = 0
)

fun ContentItemDto.toDomain() = ContentItem(
    id = id,
    section = section,
    title = title,
    subtitle = subtitle,
    description = description,
    icon = icon,
    imageUrl = imageUrl,
    // Tipo desconocido/nuevo del backend -> TEXT (solo mostrar contenido,
    // sin acción) en vez de reventar o descartar el item entero.
    type = runCatching { ContentItemType.valueOf(itemType) }.getOrDefault(ContentItemType.TEXT),
    phone = phone,
    linkUrl = linkUrl,
    deepLink = deepLink,
    buttonLabel = buttonLabel,
    buttonColor = buttonColor,
    actionUrl = actionUrl,
    sequence = sequence
)
