package com.adt.adtclient.data.dto

import com.adt.adtclient.domain.model.incidentreport.Categoria
import com.adt.adtclient.domain.model.incidentreport.EstadoReporte
import com.adt.adtclient.domain.model.incidentreport.EvidenciaPublica
import com.adt.adtclient.domain.model.incidentreport.FlujoCategoria
import com.adt.adtclient.domain.model.incidentreport.Perjudicado
import com.adt.adtclient.domain.model.incidentreport.Prioridad
import com.adt.adtclient.domain.model.incidentreport.PuntoAtencionAsignado
import com.adt.adtclient.domain.model.incidentreport.ReporteResumen
import com.adt.adtclient.domain.model.incidentreport.ReportesPagina
import com.adt.adtclient.domain.model.incidentreport.TipoMultimedia
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

/**
 * DTOs de red para las rutas api mobile (app-logica-movil-kmp.md). Los campos
 * reproducen los nombres del documento tal cual; donde el documento no fija
 * la forma exacta del cuerpo (marcado explícitamente abajo) se modeló de la
 * manera más directa posible — ajustar si el backend real difiere.
 */

// ---- Contrato de error, secc. 6 ----

@Serializable
data class MobileErrorBodyDto(
    val timestamp: String? = null,
    val status: Int? = null,
    val error: String? = null,
    val message: String? = null,
    val path: String? = null,
    val detalles: JsonElement? = null
)

// ---- Paso 0: categorías ----

@Serializable
data class CategoriaDto(
    val id: Int,
    val nombre: String,
    val flujo: String,
    val requiereMultimedia: Boolean = false
)

fun CategoriaDto.toDomain(): Categoria = Categoria(
    id = id,
    nombre = nombre,
    flujo = if (flujo.equals("COMPLETO", ignoreCase = true)) FlujoCategoria.COMPLETO else FlujoCategoria.RAPIDO,
    requiereMultimedia = requiereMultimedia
)

// ---- Paso 1: crear reporte (metadata) ----

@Serializable
data class PerjudicadoDto(
    val nombre: String? = null,
    val documentoIdentidad: String? = null,
    val telefonoContacto: String? = null,
    val relacionConIncidente: String? = null,
    val aceptaSerContactado: Boolean = false
)

fun Perjudicado.toRequestDto() = PerjudicadoDto(nombre, documentoIdentidad, telefonoContacto, relacionConIncidente, aceptaSerContactado)

@Serializable
data class CrearReporteRequestDto(
    val claveIdempotencia: String,
    val categoriaId: Int,
    val comentario: String? = null,
    val latitud: Double,
    val longitud: Double,
    val precisionMetros: Double? = null,
    val ubicacionAjustadaManualmente: Boolean = false,
    val fechaCapturaUbicacion: String,
    // Obligatorios desde api-referencia-servicios.md — a diferencia del
    // Perjudicado (siempre otra persona, opcional), el reportante ahora se
    // identifica. Ninguno de estos 4 campos vuelve en ninguna respuesta de la
    // API móvil (ni en CrearReporteResponseDto ni en el feed público de
    // GET /reportes), solo se envían.
    val reportanteNombre: String,
    val reportanteApellido: String,
    val reportanteDocumentoIdentidad: String,
    val reportanteTelefono: String? = null,
    val perjudicados: List<PerjudicadoDto>? = null
)

@Serializable
data class CrearReporteResponseDto(
    // El backend real devuelve un id numérico (ej. 6), no un string — confirmado
    // contra la respuesta real del servidor. El dominio lo sigue tratando como
    // String (id opaco, se usa tal cual en las URLs de los pasos 2/3); la
    // conversión Long -> String pasa en IncidentReportRepositoryImpl.enviarMetadata.
    val reporteId: Long,
    val codigoSeguimiento: String,
    val estado: String = "PENDIENTE",
    val requiereRevisionOperador: Boolean = false,
    val requiereMultimedia: Boolean = false,
    // Solo viene poblado junto con estado = "ASIGNADO" (matching inmediato,
    // confirmado con una respuesta real del backend, 2026-08-12, y otra vez
    // en api-ejemplos-reportes-movil.md con ambos casos: ASIGNADO con el
    // objeto poblado, PENDIENTE con `puntoAtencionAsignado: null` explícito)
    // — null en "PENDIENTE". No estaba documentado antes;
    // api-referencia-servicios.md se actualizó para reflejarlo.
    val puntoAtencionAsignado: PuntoAtencionAsignadoDto? = null
)

@Serializable
data class PuntoAtencionAsignadoDto(
    val id: Long,
    // Crudo, no enum — solo tenemos confirmado "COMISARIA" contra una
    // respuesta real; no vale la pena adivinar el resto de los valores
    // posibles (ver historial de mismatches de este módulo).
    val tipo: String,
    val nombre: String,
    val latitud: Double,
    val longitud: Double
)

fun PuntoAtencionAsignadoDto.toDomain() = PuntoAtencionAsignado(id, tipo, nombre, latitud, longitud)

// ---- Paso 2: URLs de subida de multimedia ----

@Serializable
data class MultimediaUrlRequestItemDto(
    val tipo: String,
    val mimeType: String,
    val tamanoBytes: Long,
    val duracionSegundos: Int? = null,
    val orden: Int,
    val nombreArchivoOriginal: String
)

@Serializable
data class MultimediaUrlRequestDto(
    val archivos: List<MultimediaUrlRequestItemDto>
)

// Confirmado contra el backend real (2026-08-09): la respuesta es un array
// JSON plano, uno por archivo pedido — no un objeto envolvente — y
// `multimediaId` es numérico, no string (mismo patrón que `reporteId` en
// CrearReporteResponseDto). El resto de los campos matchea lo que ya
// esperábamos: datos de subida, o un error puntual si el archivo fue
// rechazado (secc. 3 paso 2 / secc. 6).
//
// `orden` NO viene en la respuesta real (confirmado 2026-08-09: el backend
// devuelve el array en el mismo orden en que se pidió, sin ecoar el campo de
// vuelta) — se dejó opcional para no romper el parseo, pero ya no se usa para
// correlacionar: eso ahora se hace por posición en el array, ver
// IncidentReportRepositoryImpl.subirMultimediaPendiente.
@Serializable
data class MultimediaUrlResultItemDto(
    val orden: Int? = null,
    val multimediaId: Long? = null,
    val claveS3: String? = null,
    val urlSubida: String? = null,
    val expira: String? = null,
    val error: MobileErrorBodyDto? = null
)

// ---- Paso 3: confirmar multimedia ----

// Ajuste preventivo, todavía SIN confirmar contra el backend real (a
// diferencia de reporteId/multimediaId de arriba, que sí están confirmados):
// dado que el servidor usa ids numéricos en todo lo demás, es razonable
// asumir que este endpoint también espera List<Long> y no List<String>. Si
// el paso 3 falla con un mensaje de parseo, revisar acá primero.
@Serializable
data class MultimediaConfirmarRequestDto(
    val multimediaIds: List<Long>
)

@Serializable
data class MultimediaConfirmarResponseDto(
    val multimediaConfirmada: Boolean = false
)

// ---- Feed público: GET /reportes y GET /reportes/cercanos ----
// Misma forma de fila en ambos endpoints — `distanciaKm` solo viene poblado
// en la variante "cercanos" (api-referencia-servicios.md), por eso es el
// único campo nullable acá y comparten un solo DTO en vez de duplicar.
// Campo por campo contra capturas reales del backend en vivo (no inventadas)
// en api-ejemplos-reportes-movil.md, 2026-08-12 — este DTO ya matcheaba
// exactamente antes de esa doc, quedó como confirmación adicional.

// La evidencia SÍ es pública en este feed (a diferencia de los datos
// personales) — decisión explícita del backend, confirmada en
// api-referencia-servicios.md. `urlDescarga` es una GET pre-firmada generada
// de nuevo en cada consulta (expira a los 15 min por defecto) — no
// persistirla, solo usarla mientras dure la sesión de pantalla.
@Serializable
data class MultimediaResumenDto(
    val id: Long,
    val tipo: String,
    val claveS3: String? = null,
    val duracionSegundos: Int? = null,
    val tamanoBytes: Long? = null,
    val orden: Int = 0,
    val urlDescarga: String
)

fun MultimediaResumenDto.toDomain(): EvidenciaPublica = EvidenciaPublica(
    id = id,
    tipo = runCatching { TipoMultimedia.valueOf(tipo) }.getOrDefault(TipoMultimedia.FOTO),
    urlDescarga = urlDescarga,
    duracionSegundos = duracionSegundos,
    tamanoBytes = tamanoBytes,
    orden = orden
)

@Serializable
data class ReporteResumenDto(
    val id: Long,
    val codigoSeguimiento: String,
    val categoriaId: Long,
    val prioridad: String,
    val estado: String,
    val latitud: Double,
    val longitud: Double,
    val departamentoDetectado: String? = null,
    val provinciaDetectado: String? = null,
    val distritoDetectado: String? = null,
    val flujoOrigen: String,
    val multimediaConfirmada: Boolean = false,
    val requiereRevisionOperador: Boolean = false,
    val fechaCreacion: String,
    val fechaActualizacion: String,
    val distanciaKm: Double? = null,
    val multimedia: List<MultimediaResumenDto> = emptyList(),
    // TODO ACCIONABLE: pedido explícito del usuario (2026-08-12) para
    // mostrarlo en el detalle de un reporte ya creado, pero a esa fecha
    // NINGUNA respuesta real de GET /reportes lo trae — ni siquiera un
    // reporte con estado ASIGNADO (confirmado con una captura real en
    // api-ejemplos-reportes-movil.md, id 87). Hoy solo lo devuelve
    // POST /reportes en el momento de crear. Se deja el campo listo acá
    // (mismo shape que CrearReporteResponseDto.puntoAtencionAsignado) para
    // que funcione solo apenas el backend lo agregue también acá — hasta
    // entonces siempre llega null y la sección correspondiente en
    // ReporteDetalleScreen no se muestra.
    val puntoAtencionAsignado: PuntoAtencionAsignadoDto? = null
)

fun ReporteResumenDto.toDomain(): ReporteResumen = ReporteResumen(
    id = id,
    codigoSeguimiento = codigoSeguimiento,
    categoriaId = categoriaId.toInt(),
    prioridad = runCatching { Prioridad.valueOf(prioridad) }.getOrDefault(Prioridad.DESCONOCIDA),
    estado = runCatching { EstadoReporte.valueOf(estado) }.getOrDefault(EstadoReporte.DESCONOCIDO),
    latitud = latitud,
    longitud = longitud,
    departamento = departamentoDetectado,
    provincia = provinciaDetectado,
    distrito = distritoDetectado,
    flujoOrigen = if (flujoOrigen.equals("COMPLETO", ignoreCase = true)) FlujoCategoria.COMPLETO else FlujoCategoria.RAPIDO,
    multimediaConfirmada = multimediaConfirmada,
    requiereRevisionOperador = requiereRevisionOperador,
    fechaCreacionIso = fechaCreacion,
    fechaActualizacionIso = fechaActualizacion,
    distanciaKm = distanciaKm,
    multimedia = multimedia.map { it.toDomain() }.sortedBy { it.orden },
    puntoAtencionAsignado = puntoAtencionAsignado?.toDomain()
)

@Serializable
data class ReportesPageDto(
    val contenido: List<ReporteResumenDto>,
    val pagina: Int,
    val tamano: Int,
    val totalElementos: Long,
    val totalPaginas: Int
)

fun ReportesPageDto.toDomain(): ReportesPagina = ReportesPagina(
    contenido = contenido.map { it.toDomain() },
    pagina = pagina,
    tamano = tamano,
    totalElementos = totalElementos,
    totalPaginas = totalPaginas
)
