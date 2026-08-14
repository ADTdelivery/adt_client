package com.adt.adtclient.data.repository

import com.adt.adtclient.core.network.IncidentReportApiException
import com.adt.adtclient.core.network.MobileApiResult
import com.adt.adtclient.core.platform.MediaBytesReader
import com.adt.adtclient.core.platform.PlatformActions
import com.adt.adtclient.data.dto.CrearReporteRequestDto
import com.adt.adtclient.data.dto.MultimediaConfirmarRequestDto
import com.adt.adtclient.data.dto.MultimediaUrlRequestDto
import com.adt.adtclient.data.dto.MultimediaUrlRequestItemDto
import com.adt.adtclient.data.dto.toDomain
import com.adt.adtclient.data.dto.toRequestDto
import com.adt.adtclient.data.local.IncidentReportLocalStore
import com.adt.adtclient.data.remote.IncidentReportApiService
import com.adt.adtclient.data.remote.S3UploadClient
import com.adt.adtclient.domain.model.incidentreport.Categoria
import com.adt.adtclient.domain.model.incidentreport.EstadoEnvioLocal
import com.adt.adtclient.domain.model.incidentreport.EstadoMultimediaLocal
import com.adt.adtclient.domain.model.incidentreport.EstadoReporte
import com.adt.adtclient.domain.model.incidentreport.MultimediaAdjunto
import com.adt.adtclient.domain.model.incidentreport.Perjudicado
import com.adt.adtclient.domain.model.incidentreport.PuntoAtencionAsignado
import com.adt.adtclient.domain.model.incidentreport.ReporteBorrador
import com.adt.adtclient.domain.model.incidentreport.ReportesPagina
import com.adt.adtclient.domain.model.incidentreport.UbicacionReporte
import com.adt.adtclient.domain.repository.IncidentReportRepository
import com.adt.adtclient.domain.repository.PendingMediaInput
import com.adt.adtclient.domain.util.UuidGenerator
import com.adt.adtclient.util.nowEpochMillis
import com.adt.adtclient.util.nowIsoInstant
import com.adt.adtclient.util.parseIsoInstantToEpochMillis

/**
 * Implementación de [IncidentReportRepository]: orquesta los pasos 1-3 de
 * app-logica-movil-kmp.md secc. 3 sobre la cola local en
 * [IncidentReportLocalStore], subiendo binarios directamente a S3 vía
 * [S3UploadClient]. Cada método de esta clase es seguro de reintentar — la
 * cola persistida es la máquina de estados, nunca hay estado solo-en-memoria
 * que se pierda si el proceso muere a mitad de un envío (secc. 1, principio 3).
 */
class IncidentReportRepositoryImpl(
    private val apiService: IncidentReportApiService,
    private val s3UploadClient: S3UploadClient,
    private val localStore: IncidentReportLocalStore,
    private val platformActions: PlatformActions
) : IncidentReportRepository {

    companion object {
        // secc. 4.5: "límite razonable de reintentos automáticos antes de
        // requerir una acción explícita del usuario".
        private const val MAX_REINTENTOS_AUTOMATICOS = 5
    }

    override suspend fun getCategorias(forceRefresh: Boolean): Result<List<Categoria>> = runCatching {
        val cached = localStore.getCachedCategorias()
        if (!forceRefresh && !cached.isNullOrEmpty()) {
            return@runCatching cached
        }
        when (val result = apiService.getCategorias()) {
            is MobileApiResult.Success -> {
                localStore.cacheCategorias(result.data)
                result.data.map { it.toDomain() }
            }
            is MobileApiResult.Failure -> {
                // Sin red: el catálogo cacheado alcanza para iniciar un reporte offline (secc. 3, paso 0).
                cached ?: throw toException(result)
            }
        }
    }

    override suspend fun crearBorrador(
        categoria: Categoria,
        comentario: String?,
        ubicacion: UbicacionReporte?,
        reportanteNombre: String,
        reportanteApellido: String,
        reportanteDocumentoIdentidad: String,
        reportanteTelefono: String?,
        perjudicados: List<Perjudicado>,
        adjuntosLocalPaths: List<PendingMediaInput>
    ): String {
        val localId = UuidGenerator.generate()
        val multimedia = adjuntosLocalPaths.mapIndexed { index, input ->
            MultimediaAdjunto(
                localId = UuidGenerator.generate(),
                tipo = input.tipo,
                localPath = input.localPath,
                mimeType = input.mimeType,
                tamanoBytes = input.tamanoBytes,
                duracionSegundos = input.duracionSegundos,
                orden = index,
                nombreArchivoOriginal = input.nombreArchivoOriginal
            )
        }
        val borrador = ReporteBorrador(
            localId = localId,
            // Vacía a propósito: la clave de idempotencia recién se genera al
            // confirmar el envío, no al guardar el borrador (secc. 3, paso 1).
            claveIdempotencia = "",
            categoriaId = categoria.id,
            categoriaNombre = categoria.nombre,
            flujo = categoria.flujo,
            comentario = comentario,
            ubicacion = ubicacion,
            reportanteNombre = reportanteNombre,
            reportanteApellido = reportanteApellido,
            reportanteDocumentoIdentidad = reportanteDocumentoIdentidad,
            reportanteTelefono = reportanteTelefono,
            perjudicados = perjudicados,
            multimedia = multimedia,
            estadoLocal = EstadoEnvioLocal.BORRADOR_SIN_ENVIAR,
            requiereMultimedia = categoria.requiereMultimedia,
            creadoEnIso = nowIso()
        )
        localStore.upsert(borrador)
        return localId
    }

    override suspend fun enviarReporte(localId: String): Result<ReporteBorrador> = runCatching {
        var borrador = localStore.get(localId)
            ?: throw IllegalStateException("Borrador local no encontrado: $localId")

        if (borrador.reporteId == null) {
            borrador = enviarMetadata(borrador)
        }

        if (borrador.multimedia.isNotEmpty() && borrador.mediaPendiente.isNotEmpty()) {
            borrador = subirMultimediaPendiente(borrador)
        }

        borrador
    }

    override suspend fun sincronizarPendientes(): Result<Int> = runCatching {
        val pendientes = localStore.getAll().filter {
            it.estadoLocal == EstadoEnvioLocal.BORRADOR_SIN_ENVIAR ||
                it.estadoLocal == EstadoEnvioLocal.ENVIADO_PENDIENTE_MEDIA ||
                it.estadoLocal == EstadoEnvioLocal.ERROR_REINTENTAR
        }
        var procesados = 0
        // Cada borrador es independiente (secc. 4): un fallo puntual no debe
        // frenar el resto de la cola.
        for (item in pendientes) {
            val result = enviarReporte(item.localId)
            if (result.isSuccess) procesados++
        }
        procesados
    }

    override suspend fun listarReportes(
        estados: List<EstadoReporte>,
        page: Int,
        size: Int,
        sort: List<String>
    ): Result<ReportesPagina> = runCatching {
        when (val result = apiService.getReportes(estados.map { it.name }, page, size, sort)) {
            is MobileApiResult.Success -> result.data.toDomain()
            is MobileApiResult.Failure -> throw toException(result)
        }
    }

    override suspend fun listarReportesCercanos(
        latitud: Double,
        longitud: Double,
        radioKm: Double,
        estados: List<EstadoReporte>,
        page: Int,
        size: Int
    ): Result<ReportesPagina> = runCatching {
        when (val result = apiService.getReportesCercanos(latitud, longitud, radioKm, estados.map { it.name }, page, size)) {
            is MobileApiResult.Success -> result.data.toDomain()
            is MobileApiResult.Failure -> throw toException(result)
        }
    }

    // ---- Paso 1 ----

    private suspend fun enviarMetadata(borradorInicial: ReporteBorrador): ReporteBorrador {
        // Se genera una única vez y se reutiliza en todo reintento posterior,
        // sin importar cuánto tiempo pase (secc. 3 paso 1 / secc. 4 último párrafo).
        val claveIdempotencia = borradorInicial.claveIdempotencia.ifBlank { UuidGenerator.generate() }
        var borrador = borradorInicial.copy(claveIdempotencia = claveIdempotencia, estadoLocal = EstadoEnvioLocal.ENVIANDO)
        localStore.upsert(borrador)

        val ubicacion = borrador.ubicacion
        val request = CrearReporteRequestDto(
            claveIdempotencia = claveIdempotencia,
            categoriaId = borrador.categoriaId,
            comentario = borrador.comentario,
            latitud = ubicacion?.latitud ?: 0.0,
            longitud = ubicacion?.longitud ?: 0.0,
            precisionMetros = ubicacion?.precisionMetros,
            ubicacionAjustadaManualmente = ubicacion?.ajustadaManualmente ?: false,
            fechaCapturaUbicacion = ubicacion?.fechaCapturaIso ?: borrador.creadoEnIso,
            reportanteNombre = borrador.reportanteNombre,
            reportanteApellido = borrador.reportanteApellido,
            reportanteDocumentoIdentidad = borrador.reportanteDocumentoIdentidad,
            reportanteTelefono = borrador.reportanteTelefono?.takeIf { it.isNotBlank() },
            perjudicados = borrador.perjudicados.takeIf { it.isNotEmpty() }?.map { it.toRequestDto() }
        )

        return when (val result = apiService.crearReporte(request)) {
            is MobileApiResult.Success -> {
                val data = result.data
                borrador = borrador.copy(
                    reporteId = data.reporteId.toString(),
                    codigoSeguimiento = data.codigoSeguimiento,
                    estadoServidor = runCatching { EstadoReporte.valueOf(data.estado) }.getOrNull(),
                    puntoAtencionAsignado = data.puntoAtencionAsignado?.let {
                        PuntoAtencionAsignado(it.id, it.tipo, it.nombre, it.latitud, it.longitud)
                    },
                    requiereRevisionOperador = data.requiereRevisionOperador,
                    requiereMultimedia = data.requiereMultimedia,
                    estadoLocal = if (borrador.multimedia.isEmpty()) {
                        EstadoEnvioLocal.ENVIADO_COMPLETO
                    } else {
                        EstadoEnvioLocal.ENVIADO_PENDIENTE_MEDIA
                    },
                    ultimoIntentoIso = nowIso(),
                    ultimoError = null,
                    intentosFallidos = 0
                )
                localStore.upsert(borrador)
                borrador
            }
            is MobileApiResult.Failure -> {
                borrador = registrarFallo(borrador, result)
                localStore.upsert(borrador)
                throw toException(result)
            }
        }
    }

    // ---- Pasos 2 y 3 ----

    private suspend fun subirMultimediaPendiente(borradorInicial: ReporteBorrador): ReporteBorrador {
        var borrador = borradorInicial
        val reporteId = borrador.reporteId ?: return borrador

        // Paso 2: pedir urlSubida para lo que no la tenga, o cuya URL ya expiró.
        // Reintentar con el mismo `orden` reutiliza el registro existente en el
        // backend (clave S3 determinística) en vez de crear uno nuevo.
        val necesitanUrl = borrador.multimedia.filter {
            it.estado == EstadoMultimediaLocal.PENDIENTE_URL ||
                (it.estado == EstadoMultimediaLocal.URL_OBTENIDA && urlExpirada(it))
        }
        if (necesitanUrl.isNotEmpty()) {
            val items = necesitanUrl.map { adj ->
                MultimediaUrlRequestItemDto(
                    tipo = adj.tipo.name,
                    mimeType = adj.mimeType,
                    tamanoBytes = adj.tamanoBytes,
                    duracionSegundos = adj.duracionSegundos,
                    orden = adj.orden,
                    nombreArchivoOriginal = adj.nombreArchivoOriginal
                )
            }
            when (val result = apiService.solicitarUrlsMultimedia(reporteId, MultimediaUrlRequestDto(items))) {
                is MobileApiResult.Success -> {
                    // El backend real NO ecoa `orden` de vuelta (confirmado 2026-08-09) —
                    // correlaciona por posición: la respuesta viene en el mismo orden que
                    // `items`, que a su vez viene en el mismo orden que `necesitanUrl`.
                    // Si el tamaño no matchea (p. ej. el backend omitió un ítem en vez de
                    // devolver un error puntual), lo que sobra de `necesitanUrl` queda sin
                    // tocar y se reintenta en el próximo sync — no rompe nada.
                    val porLocalId = necesitanUrl.zip(result.data)
                        .associate { (solicitado, respuesta) -> solicitado.localId to respuesta }
                    borrador = borrador.copy(
                        multimedia = borrador.multimedia.map { adj ->
                            val r = porLocalId[adj.localId] ?: return@map adj
                            when {
                                r.error != null || r.urlSubida == null || r.multimediaId == null -> {
                                    // 422 puntual: se descarta este archivo, el resto sigue su curso (secc. 3 paso 2 / secc. 6).
                                    adj.copy(
                                        estado = EstadoMultimediaLocal.FALLIDO,
                                        ultimoError = r.error?.message ?: "El servidor rechazó este archivo"
                                    )
                                }
                                else -> adj.copy(
                                    estado = EstadoMultimediaLocal.URL_OBTENIDA,
                                    multimediaId = r.multimediaId.toString(),
                                    claveS3 = r.claveS3,
                                    urlSubida = r.urlSubida,
                                    urlExpiraIso = r.expira
                                )
                            }
                        }
                    )
                    localStore.upsert(borrador)
                }
                is MobileApiResult.Failure -> {
                    borrador = registrarFallo(borrador, result)
                    localStore.upsert(borrador)
                    return borrador
                }
            }
        }

        // Subida directa a S3 (el backend nunca ve el binario, secc. 3 paso 2).
        val listosParaSubir = borrador.multimedia.filter { it.estado == EstadoMultimediaLocal.URL_OBTENIDA }
        for (adj in listosParaSubir) {
            val url = adj.urlSubida
            val bytes = if (url != null) leerBytesLocal(adj.localPath) else null
            borrador = when {
                url == null -> borrador
                bytes == null -> actualizarAdjunto(borrador, adj.localId) {
                    it.copy(ultimoError = "No se pudo leer el archivo local, se reintentará")
                }
                else -> {
                    val resultado = s3UploadClient.uploadPut(url, bytes, adj.mimeType)
                    actualizarAdjunto(borrador, adj.localId) {
                        if (resultado.exito) {
                            it.copy(estado = EstadoMultimediaLocal.SUBIDO, ultimoError = null)
                        } else {
                            // No confirmado con éxito 200/204 → no se marca SUBIDO, se reintenta en el próximo sync.
                            it.copy(ultimoError = "Falló la subida a S3, se reintentará: ${resultado.mensaje}")
                        }
                    }
                }
            }
            localStore.upsert(borrador)
        }

        // Paso 3: confirmar únicamente lo que terminó de subir con éxito.
        // Puede ser una confirmación parcial (secc. 3 paso 3) — no bloquea el resto.
        val confirmables = borrador.multimedia.filter { it.estado == EstadoMultimediaLocal.SUBIDO }
        if (confirmables.isNotEmpty()) {
            val ids = confirmables.mapNotNull { it.multimediaId?.toLongOrNull() }
            when (val result = apiService.confirmarMultimedia(reporteId, MultimediaConfirmarRequestDto(ids))) {
                is MobileApiResult.Success -> {
                    borrador = borrador.copy(
                        multimedia = borrador.multimedia.map { adj ->
                            if (adj.estado == EstadoMultimediaLocal.SUBIDO) adj.copy(estado = EstadoMultimediaLocal.CONFIRMADO) else adj
                        }
                    )
                }
                is MobileApiResult.Failure -> {
                    // Reintentable sin efectos adversos (secc. 3 paso 3): se vuelve a
                    // confirmar en el próximo sync, quedan en SUBIDO mientras tanto.
                    borrador = registrarFallo(borrador, result)
                }
            }
            localStore.upsert(borrador)
        }

        val quedaPendiente = borrador.multimedia.any {
            it.estado != EstadoMultimediaLocal.CONFIRMADO && it.estado != EstadoMultimediaLocal.FALLIDO
        }
        // El error de un adjunto (p. ej. "no se pudo conectar al servidor de
        // archivos") solo vivía en MultimediaAdjunto.ultimoError, que hoy no se
        // muestra en ningún lado de la UI — se refleja acá también a nivel
        // reporte para que "Mis reportes" no se quede mudo en "subiendo
        // evidencia..." sin explicar por qué.
        val errorAdjunto = borrador.multimedia.firstOrNull { it.ultimoError != null }?.ultimoError
        borrador = borrador.copy(
            estadoLocal = if (quedaPendiente) EstadoEnvioLocal.ENVIADO_PENDIENTE_MEDIA else EstadoEnvioLocal.ENVIADO_COMPLETO,
            ultimoIntentoIso = nowIso(),
            ultimoError = if (quedaPendiente) errorAdjunto ?: borrador.ultimoError else null
        )
        localStore.upsert(borrador)
        return borrador
    }

    // ---- Helpers ----

    private fun registrarFallo(borrador: ReporteBorrador, failure: MobileApiResult.Failure): ReporteBorrador {
        val mensaje = when (failure.httpStatus) {
            401 -> {
                // Config de la app, no accionable por el usuario (secc. 6) — se
                // deja rastro en consola a modo de canal de diagnóstico mínimo.
                println("[IncidentReport] 401 en api/mobile/** — API key ausente o inválida (build vieja o config de CI rota)")
                "No se pudo enviar el reporte por un problema de la app. Intenta más tarde."
            }
            422 -> failure.error?.message ?: "Algunos datos no fueron aceptados por el servidor."
            else -> failure.error?.message ?: "No se pudo conectar. Se reintentará automáticamente."
        }
        val intentos = borrador.intentosFallidos + 1
        return borrador.copy(
            intentosFallidos = intentos,
            ultimoError = mensaje,
            ultimoIntentoIso = nowIso(),
            estadoLocal = when {
                intentos >= MAX_REINTENTOS_AUTOMATICOS -> EstadoEnvioLocal.ERROR_REINTENTAR
                borrador.reporteId != null -> EstadoEnvioLocal.ENVIADO_PENDIENTE_MEDIA
                else -> EstadoEnvioLocal.BORRADOR_SIN_ENVIAR
            }
        )
    }

    private fun actualizarAdjunto(
        borrador: ReporteBorrador,
        adjuntoLocalId: String,
        transform: (MultimediaAdjunto) -> MultimediaAdjunto
    ): ReporteBorrador = borrador.copy(
        multimedia = borrador.multimedia.map { if (it.localId == adjuntoLocalId) transform(it) else it }
    )

    private fun urlExpirada(adjunto: MultimediaAdjunto): Boolean {
        val expiraIso = adjunto.urlExpiraIso ?: return true
        val expiraMillis = parseIsoInstantToEpochMillis(expiraIso) ?: return true
        return expiraMillis <= nowEpochMillis()
    }

    private suspend fun leerBytesLocal(path: String): ByteArray? =
        MediaBytesReader.readBytes(platformActions, path)

    private fun toException(failure: MobileApiResult.Failure): Exception =
        IncidentReportApiException(failure.httpStatus, failure.error?.message ?: "Error de red (${failure.httpStatus})")

    private fun nowIso(): String = nowIsoInstant()
}
