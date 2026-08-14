package com.adt.adtclient.domain.model.incidentreport

/**
 * Modelos de dominio para el flujo de reporte de incidentes (app del vecino).
 * Ver app-logica-movil-kmp.md y api-referencia-servicios.md en la raíz del
 * repo para el documento de negocio completo — este archivo reproduce sus
 * conceptos 1:1:
 *
 * - El reportante se identifica (nombre/apellido/documento obligatorios,
 *   teléfono opcional — api-referencia-servicios.md, `POST /reportes`), pero
 *   esos datos nunca viajan de vuelta por la API móvil: el listado público
 *   (`GET /reportes`, `GET /reportes/cercanos`) no incluye ningún dato
 *   personal, ni del reportante ni del [Perjudicado].
 * - El [Perjudicado] es siempre otra persona, opcional.
 * - [ReporteBorrador] modela la máquina de estados local descrita en la
 *   secc. 3/4 de app-logica-movil-kmp.md (cada paso puede fallar
 *   independientemente por la red).
 */

enum class FlujoCategoria { RAPIDO, COMPLETO }

enum class TipoMultimedia { FOTO, VIDEO, AUDIO }

/** Estado público de un reporte (api-referencia-servicios.md). `DESCONOCIDO` es un fallback local si el backend agrega un valor nuevo. */
enum class EstadoReporte {
    PENDIENTE, ASIGNADO, EN_ATENCION, RESUELTO, REASIGNADO, DESCARTADO, FALSO_REPORTE, DESCONOCIDO
}

/** Prioridad calculada por el backend a partir de la categoría. `DESCONOCIDA` es el mismo tipo de fallback que [EstadoReporte.DESCONOCIDO]. */
enum class Prioridad { ALTA, MEDIA, BAJA, DESCONOCIDA }

data class Categoria(
    val id: Int,
    val nombre: String,
    val flujo: FlujoCategoria,
    val requiereMultimedia: Boolean
)

/** El afectado, si aplica — nunca el reportante (secc. 1, principio 2). Todo opcional. */
data class Perjudicado(
    val nombre: String? = null,
    val documentoIdentidad: String? = null,
    val telefonoContacto: String? = null,
    val relacionConIncidente: String? = null,
    val aceptaSerContactado: Boolean = false
)

/**
 * Ubicación capturada en el dispositivo. [fechaCapturaIso] es el instante real de
 * la captura GPS (no el de envío) — crítico para reportes armados offline
 * (secc. 1, principio 3 y secc. 3, paso 1).
 */
data class UbicacionReporte(
    val latitud: Double,
    val longitud: Double,
    val precisionMetros: Double?,
    val ajustadaManualmente: Boolean,
    val fechaCapturaIso: String
)

enum class EstadoMultimediaLocal {
    PENDIENTE_URL,   // aún no se pidió urlSubida (paso 2)
    URL_OBTENIDA,    // se tiene urlSubida vigente, falta subir el binario
    SUBIENDO,
    SUBIDO,          // PUT a S3 exitoso, falta confirmar (paso 3)
    CONFIRMADO,
    FALLIDO          // descartado tras agotar reintentos razonables (422 puntual o error definitivo)
}

/**
 * Un adjunto en curso. `orden` es la clave determinística que permite reintentar
 * el paso 2 sin duplicar (secc. 3, paso 2).
 */
data class MultimediaAdjunto(
    val localId: String,
    val tipo: TipoMultimedia,
    val localPath: String,
    val mimeType: String,
    val tamanoBytes: Long,
    val duracionSegundos: Int? = null,
    val orden: Int,
    val nombreArchivoOriginal: String,
    val estado: EstadoMultimediaLocal = EstadoMultimediaLocal.PENDIENTE_URL,
    val multimediaId: String? = null,
    val claveS3: String? = null,
    val urlSubida: String? = null,
    val urlExpiraIso: String? = null,
    val ultimoError: String? = null
)

/** Estado local (en el dispositivo) del envío. */
enum class EstadoEnvioLocal {
    BORRADOR_SIN_ENVIAR,       // el usuario no confirmó el envío todavía (o el paso 1 nunca llegó a completarse)
    ENVIANDO,                  // sync en curso (paso 1, o pasos 2/3 de multimedia pendiente)
    ENVIADO_PENDIENTE_MEDIA,   // paso 1 ok, tiene codigoSeguimiento, falta terminar de subir evidencia
    ENVIADO_COMPLETO,          // paso 1 ok y (si aplicaba) toda la multimedia confirmada
    ERROR_REINTENTAR           // agotó reintentos automáticos, requiere acción explícita del usuario
}

/**
 * Un reporte tal como vive en la cola local — desde que el usuario arma el
 * borrador hasta que queda enviado. `claveIdempotencia` se genera una única
 * vez al confirmar el envío y se reutiliza en todos los reintentos (secc. 4).
 */
data class ReporteBorrador(
    val localId: String,
    val claveIdempotencia: String,
    val categoriaId: Int,
    val categoriaNombre: String,
    val flujo: FlujoCategoria,
    val comentario: String?,
    val ubicacion: UbicacionReporte?,
    val reportanteNombre: String,
    val reportanteApellido: String,
    val reportanteDocumentoIdentidad: String,
    val reportanteTelefono: String?,
    val perjudicados: List<Perjudicado> = emptyList(),
    val multimedia: List<MultimediaAdjunto> = emptyList(),
    val estadoLocal: EstadoEnvioLocal = EstadoEnvioLocal.BORRADOR_SIN_ENVIAR,
    val reporteId: String? = null,
    val codigoSeguimiento: String? = null,
    // Estado del servidor devuelto por POST /reportes ("PENDIENTE"|"ASIGNADO"
    // según api-referencia-servicios.md) — distinto de estadoLocal, que es la
    // máquina de estados del envío en el dispositivo. Se usa en la pantalla
    // de éxito para saber si ya matcheó a un punto de atención o no.
    val estadoServidor: EstadoReporte? = null,
    // Solo viene poblado junto con estadoServidor == ASIGNADO (matching
    // inmediato) — confirmado contra una respuesta real del backend,
    // 2026-08-12. Antes de esto no existía ningún endpoint que lo expusiera
    // (ver ReporteEncontradoScreen, que tenía un doc-comment explicando esa
    // ausencia — ya desactualizado).
    val puntoAtencionAsignado: PuntoAtencionAsignado? = null,
    val requiereRevisionOperador: Boolean = false,
    val requiereMultimedia: Boolean = false,
    val creadoEnIso: String,
    val ultimoIntentoIso: String? = null,
    val intentosFallidos: Int = 0,
    val ultimoError: String? = null
) {
    /** Todo lo que el paso 1 necesita ya se completó y hay un código para mostrar. */
    val fueEnviado: Boolean
        get() = reporteId != null && codigoSeguimiento != null

    val mediaPendiente: List<MultimediaAdjunto>
        get() = multimedia.filter { it.estado != EstadoMultimediaLocal.CONFIRMADO && it.estado != EstadoMultimediaLocal.FALLIDO }
}

/** El punto de atención (comisaría/serenazgo) al que matcheó un reporte en el acto — ver el comentario en `ReporteBorrador.puntoAtencionAsignado`. */
data class PuntoAtencionAsignado(
    val id: Long,
    val tipo: String,
    val nombre: String,
    val latitud: Double,
    val longitud: Double
)

/**
 * Una fila del feed público de reportes (`GET /reportes`, `GET /reportes/cercanos`
 * — api-referencia-servicios.md). Deliberadamente sin ningún dato personal: es
 * lo mismo que ve cualquiera con la API key de la app, de cualquier reporte
 * del sistema, no solo los propios. `categoriaNombre` no viene en la
 * respuesta (solo `categoriaId`) — se resuelve en la UI contra el catálogo ya
 * cacheado por [Categoria]. `distanciaKm` solo viene poblado cuando el
 * resumen vino de la búsqueda "cercanos"; en el listado general queda null.
 */
data class ReporteResumen(
    val id: Long,
    val codigoSeguimiento: String,
    val categoriaId: Int,
    val prioridad: Prioridad,
    val estado: EstadoReporte,
    val latitud: Double,
    val longitud: Double,
    val departamento: String?,
    val provincia: String?,
    val distrito: String?,
    val flujoOrigen: FlujoCategoria,
    val multimediaConfirmada: Boolean,
    val requiereRevisionOperador: Boolean,
    val fechaCreacionIso: String,
    val fechaActualizacionIso: String,
    val distanciaKm: Double? = null,
    val multimedia: List<EvidenciaPublica> = emptyList(),
    // Casi siempre null hoy — ningún GET /reportes real lo devuelve todavía
    // (ver el TODO en ReporteResumenDto), solo POST /reportes al crear. Listo
    // para cuando el backend lo agregue acá también.
    val puntoAtencionAsignado: PuntoAtencionAsignado? = null
) {
    /** "Distrito, Provincia" si el matching geográfico ya corrió; null si el reporte todavía no fue ubicado administrativamente. */
    val ubicacionLegible: String?
        get() = listOfNotNull(distrito, provincia).takeIf { it.isNotEmpty() }?.joinToString(", ")
}

/**
 * Un archivo de evidencia ya confirmado, tal como lo devuelve el feed
 * público (api-referencia-servicios.md, 2026-08-11: "la evidencia... sí es
 * pública — decisión explícita distinta de la de los datos personales, no un
 * descuido"). `urlDescarga` es una GET pre-firmada que se regenera en cada
 * consulta y expira a los 15 min — no persistir más allá de la sesión de
 * pantalla en la que se pidió. Distinto de [MultimediaAdjunto], que modela
 * el archivo local todavía sin confirmar, camino al servidor.
 */
data class EvidenciaPublica(
    val id: Long,
    val tipo: TipoMultimedia,
    val urlDescarga: String,
    val duracionSegundos: Int? = null,
    val tamanoBytes: Long? = null,
    val orden: Int = 0
)

/** Página tal como la devuelven ambos endpoints de listado (misma forma, comparten DTO en la capa de red). */
data class ReportesPagina(
    val contenido: List<ReporteResumen>,
    val pagina: Int,
    val tamano: Int,
    val totalElementos: Long,
    val totalPaginas: Int
) {
    val hayMasPaginas: Boolean get() = pagina + 1 < totalPaginas
}
