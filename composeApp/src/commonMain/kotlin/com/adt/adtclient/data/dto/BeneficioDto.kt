package com.adt.adtclient.data.dto

import com.adt.adtclient.domain.model.Beneficio
import com.adt.adtclient.domain.model.CoberturaBeneficio
import com.adt.adtclient.domain.model.MediaBeneficio
import com.adt.adtclient.domain.model.Proveedor
import com.adt.adtclient.domain.model.RecomendacionBeneficio
import com.adt.adtclient.domain.model.StaffBeneficio
import com.adt.adtclient.domain.model.TipoMediaBeneficio
import kotlinx.serialization.Serializable

/**
 * `GET /v1/beneficios` — cada campo corresponde 1:1 con
 * `domain/model/Beneficio.kt`, confirmado contra
 * `context/registrar-cliente-servicios-implementados.md` sección 5.
 */
@Serializable
data class BeneficioDto(
    val id: String = "",
    val categoria: String = "",
    val proveedor: ProveedorDto = ProveedorDto(),
    val titulo: String = "",
    val imagenCard: String = "",
    val descripcionCorta: String = "",
    val multimedia: List<MediaBeneficioDto> = emptyList(),
    val staff: List<StaffBeneficioDto> = emptyList(),
    val cubre: List<CoberturaBeneficioDto> = emptyList(),
    val recomendaciones: List<RecomendacionBeneficioDto> = emptyList()
)

@Serializable
data class ProveedorDto(val nombre: String = "", val logoUrl: String? = null)

@Serializable
data class MediaBeneficioDto(val tipo: String = "IMAGEN", val url: String = "")

@Serializable
data class StaffBeneficioDto(
    val nombre: String = "",
    val especialidad: String = "",
    val whatsapp: String = "",
    val avatarUrl: String? = null
)

@Serializable
data class CoberturaBeneficioDto(val icono: String = "", val texto: String = "")

@Serializable
data class RecomendacionBeneficioDto(val icono: String = "", val titulo: String = "", val texto: String = "")

fun BeneficioDto.toDomain() = Beneficio(
    id = id,
    categoria = categoria,
    proveedor = Proveedor(nombre = proveedor.nombre, logoUrl = proveedor.logoUrl),
    titulo = titulo,
    imagenCard = imagenCard,
    descripcionCorta = descripcionCorta,
    multimedia = multimedia.map {
        MediaBeneficio(
            tipo = if (it.tipo == "VIDEO") TipoMediaBeneficio.VIDEO else TipoMediaBeneficio.IMAGEN,
            url = it.url
        )
    },
    staff = staff.map {
        StaffBeneficio(nombre = it.nombre, especialidad = it.especialidad, whatsapp = it.whatsapp, avatarUrl = it.avatarUrl)
    },
    cubre = cubre.map { CoberturaBeneficio(icono = it.icono, texto = it.texto) },
    recomendaciones = recomendaciones.map { RecomendacionBeneficio(icono = it.icono, titulo = it.titulo, texto = it.texto) }
)
