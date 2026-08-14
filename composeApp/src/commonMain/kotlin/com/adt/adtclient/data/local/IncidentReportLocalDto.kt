package com.adt.adtclient.data.local

import com.adt.adtclient.domain.model.incidentreport.EstadoEnvioLocal
import com.adt.adtclient.domain.model.incidentreport.EstadoMultimediaLocal
import com.adt.adtclient.domain.model.incidentreport.EstadoReporte
import com.adt.adtclient.domain.model.incidentreport.FlujoCategoria
import com.adt.adtclient.domain.model.incidentreport.MultimediaAdjunto
import com.adt.adtclient.domain.model.incidentreport.Perjudicado
import com.adt.adtclient.domain.model.incidentreport.PuntoAtencionAsignado
import com.adt.adtclient.domain.model.incidentreport.ReporteBorrador
import com.adt.adtclient.domain.model.incidentreport.TipoMultimedia
import com.adt.adtclient.domain.model.incidentreport.UbicacionReporte
import kotlinx.serialization.Serializable

/**
 * Espejo serializable de los modelos de dominio en domain/model/incidentreport,
 * usado únicamente para persistir la cola local en Settings como JSON (ver
 * IncidentReportLocalStore). El dominio se mantiene libre de anotaciones de
 * kotlinx.serialization a propósito — esta es la única frontera que necesita
 * (de/)serializar.
 */

@Serializable
data class PerjudicadoLocalDto(
    val nombre: String? = null,
    val documentoIdentidad: String? = null,
    val telefonoContacto: String? = null,
    val relacionConIncidente: String? = null,
    val aceptaSerContactado: Boolean = false
)

fun Perjudicado.toLocalDto() = PerjudicadoLocalDto(nombre, documentoIdentidad, telefonoContacto, relacionConIncidente, aceptaSerContactado)
fun PerjudicadoLocalDto.toDomain() = Perjudicado(nombre, documentoIdentidad, telefonoContacto, relacionConIncidente, aceptaSerContactado)

@Serializable
data class UbicacionLocalDto(
    val latitud: Double,
    val longitud: Double,
    val precisionMetros: Double? = null,
    val ajustadaManualmente: Boolean = false,
    val fechaCapturaIso: String
)

fun UbicacionReporte.toLocalDto() = UbicacionLocalDto(latitud, longitud, precisionMetros, ajustadaManualmente, fechaCapturaIso)
fun UbicacionLocalDto.toDomain() = UbicacionReporte(latitud, longitud, precisionMetros, ajustadaManualmente, fechaCapturaIso)

@Serializable
data class MultimediaAdjuntoLocalDto(
    val localId: String,
    val tipo: String,
    val localPath: String,
    val mimeType: String,
    val tamanoBytes: Long,
    val duracionSegundos: Int? = null,
    val orden: Int,
    val nombreArchivoOriginal: String,
    val estado: String,
    val multimediaId: String? = null,
    val claveS3: String? = null,
    val urlSubida: String? = null,
    val urlExpiraIso: String? = null,
    val ultimoError: String? = null
)

fun MultimediaAdjunto.toLocalDto() = MultimediaAdjuntoLocalDto(
    localId, tipo.name, localPath, mimeType, tamanoBytes, duracionSegundos, orden,
    nombreArchivoOriginal, estado.name, multimediaId, claveS3, urlSubida, urlExpiraIso, ultimoError
)

fun MultimediaAdjuntoLocalDto.toDomain() = MultimediaAdjunto(
    localId = localId,
    tipo = runCatching { TipoMultimedia.valueOf(tipo) }.getOrDefault(TipoMultimedia.FOTO),
    localPath = localPath,
    mimeType = mimeType,
    tamanoBytes = tamanoBytes,
    duracionSegundos = duracionSegundos,
    orden = orden,
    nombreArchivoOriginal = nombreArchivoOriginal,
    estado = runCatching { EstadoMultimediaLocal.valueOf(estado) }.getOrDefault(EstadoMultimediaLocal.PENDIENTE_URL),
    multimediaId = multimediaId,
    claveS3 = claveS3,
    urlSubida = urlSubida,
    urlExpiraIso = urlExpiraIso,
    ultimoError = ultimoError
)

@Serializable
data class PuntoAtencionAsignadoLocalDto(
    val id: Long,
    val tipo: String,
    val nombre: String,
    val latitud: Double,
    val longitud: Double
)

fun PuntoAtencionAsignado.toLocalDto() = PuntoAtencionAsignadoLocalDto(id, tipo, nombre, latitud, longitud)
fun PuntoAtencionAsignadoLocalDto.toDomain() = PuntoAtencionAsignado(id, tipo, nombre, latitud, longitud)

@Serializable
data class ReporteBorradorLocalDto(
    val localId: String,
    val claveIdempotencia: String,
    val categoriaId: Int,
    val categoriaNombre: String,
    val flujo: String,
    val comentario: String? = null,
    val ubicacion: UbicacionLocalDto? = null,
    val reportanteNombre: String = "",
    val reportanteApellido: String = "",
    val reportanteDocumentoIdentidad: String = "",
    val reportanteTelefono: String? = null,
    val perjudicados: List<PerjudicadoLocalDto> = emptyList(),
    val multimedia: List<MultimediaAdjuntoLocalDto> = emptyList(),
    val estadoLocal: String,
    val reporteId: String? = null,
    val codigoSeguimiento: String? = null,
    val estadoServidor: String? = null,
    val puntoAtencionAsignado: PuntoAtencionAsignadoLocalDto? = null,
    val requiereRevisionOperador: Boolean = false,
    val requiereMultimedia: Boolean = false,
    val creadoEnIso: String,
    val ultimoIntentoIso: String? = null,
    val intentosFallidos: Int = 0,
    val ultimoError: String? = null
)

fun ReporteBorrador.toLocalDto() = ReporteBorradorLocalDto(
    localId, claveIdempotencia, categoriaId, categoriaNombre, flujo.name, comentario,
    ubicacion?.toLocalDto(), reportanteNombre, reportanteApellido, reportanteDocumentoIdentidad, reportanteTelefono,
    perjudicados.map { it.toLocalDto() }, multimedia.map { it.toLocalDto() },
    estadoLocal.name, reporteId, codigoSeguimiento, estadoServidor?.name, puntoAtencionAsignado?.toLocalDto(),
    requiereRevisionOperador, requiereMultimedia,
    creadoEnIso, ultimoIntentoIso, intentosFallidos, ultimoError
)

fun ReporteBorradorLocalDto.toDomain() = ReporteBorrador(
    localId = localId,
    claveIdempotencia = claveIdempotencia,
    categoriaId = categoriaId,
    categoriaNombre = categoriaNombre,
    flujo = runCatching { FlujoCategoria.valueOf(flujo) }.getOrDefault(FlujoCategoria.RAPIDO),
    comentario = comentario,
    ubicacion = ubicacion?.toDomain(),
    reportanteNombre = reportanteNombre,
    reportanteApellido = reportanteApellido,
    reportanteDocumentoIdentidad = reportanteDocumentoIdentidad,
    reportanteTelefono = reportanteTelefono,
    perjudicados = perjudicados.map { it.toDomain() },
    multimedia = multimedia.map { it.toDomain() },
    estadoLocal = runCatching { EstadoEnvioLocal.valueOf(estadoLocal) }.getOrDefault(EstadoEnvioLocal.BORRADOR_SIN_ENVIAR),
    reporteId = reporteId,
    codigoSeguimiento = codigoSeguimiento,
    estadoServidor = estadoServidor?.let { runCatching { EstadoReporte.valueOf(it) }.getOrNull() },
    puntoAtencionAsignado = puntoAtencionAsignado?.toDomain(),
    requiereRevisionOperador = requiereRevisionOperador,
    requiereMultimedia = requiereMultimedia,
    creadoEnIso = creadoEnIso,
    ultimoIntentoIso = ultimoIntentoIso,
    intentosFallidos = intentosFallidos,
    ultimoError = ultimoError
)
