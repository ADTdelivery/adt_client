package com.adt.adtclient.domain.repository

import com.adt.adtclient.domain.model.incidentreport.Categoria
import com.adt.adtclient.domain.model.incidentreport.EstadoReporte
import com.adt.adtclient.domain.model.incidentreport.Perjudicado
import com.adt.adtclient.domain.model.incidentreport.ReporteBorrador
import com.adt.adtclient.domain.model.incidentreport.ReportesPagina
import com.adt.adtclient.domain.model.incidentreport.UbicacionReporte

/**
 * Reportes de incidentes (app del vecino). Ver app-logica-movil-kmp.md y
 * api-referencia-servicios.md.
 *
 * A diferencia del resto de repositorios de la app, este NO depende de
 * [com.adt.adtclient.core.storage.SessionManager]: no hay login de persona
 * en esta superficie (la credencial es la API key fija de la app, no una
 * sesión), la única cola persistente es local a este módulo.
 */
interface IncidentReportRepository {

    /** Catálogo de categorías activas. Cachea localmente; ver [Categoria]. */
    suspend fun getCategorias(forceRefresh: Boolean = false): Result<List<Categoria>>

    /**
     * Crea un borrador local (paso 0, previo a cualquier llamada de red) y lo
     * deja en estado BORRADOR_SIN_ENVIAR. Devuelve el `localId` generado.
     * `reportanteNombre`/`reportanteApellido`/`reportanteDocumentoIdentidad`
     * son obligatorios en el backend (api-referencia-servicios.md); `reportanteTelefono` es opcional.
     */
    suspend fun crearBorrador(
        categoria: Categoria,
        comentario: String?,
        ubicacion: UbicacionReporte?,
        reportanteNombre: String,
        reportanteApellido: String,
        reportanteDocumentoIdentidad: String,
        reportanteTelefono: String?,
        perjudicados: List<Perjudicado>,
        adjuntosLocalPaths: List<PendingMediaInput>
    ): String

    /**
     * Confirma el envío de un borrador: genera (o reutiliza) la clave de
     * idempotencia y ejecuta los pasos 1-3 (secc. 3). Es seguro llamarla de
     * nuevo sobre el mismo `localId` ante un fallo de red a mitad de camino.
     */
    suspend fun enviarReporte(localId: String): Result<ReporteBorrador>

    /**
     * Recorre la cola local y reintenta todo lo pendiente (secc. 4). Pensada
     * para dispararse al recuperar conectividad o por un botón "reintentar
     * ahora"; nunca falla duro, cada ítem se procesa de forma independiente.
     */
    suspend fun sincronizarPendientes(): Result<Int>

    /**
     * Feed público de reportes del sistema, paginado (`GET /reportes`) — sin
     * datos personales, ver [com.adt.adtclient.domain.model.incidentreport.ReporteResumen].
     */
    suspend fun listarReportes(
        estados: List<EstadoReporte> = emptyList(),
        page: Int = 0,
        size: Int = 20,
        sort: List<String> = emptyList()
    ): Result<ReportesPagina>

    /** Igual que [listarReportes] pero acotado a un radio alrededor de una coordenada, ordenado por cercanía (`GET /reportes/cercanos`). */
    suspend fun listarReportesCercanos(
        latitud: Double,
        longitud: Double,
        radioKm: Double,
        estados: List<EstadoReporte> = emptyList(),
        page: Int = 0,
        size: Int = 20
    ): Result<ReportesPagina>
}

/** Un archivo elegido en el dispositivo, todavía sin subir. */
data class PendingMediaInput(
    val tipo: com.adt.adtclient.domain.model.incidentreport.TipoMultimedia,
    val localPath: String,
    val mimeType: String,
    val tamanoBytes: Long,
    val duracionSegundos: Int? = null,
    val nombreArchivoOriginal: String
)
