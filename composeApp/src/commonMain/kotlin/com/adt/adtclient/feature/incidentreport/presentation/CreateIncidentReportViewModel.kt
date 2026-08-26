package com.adt.adtclient.feature.incidentreport.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adt.adtclient.core.platform.LocationProvider
import com.adt.adtclient.core.platform.MediaBytesReader
import com.adt.adtclient.core.platform.PlatformActions
import com.adt.adtclient.core.storage.SessionManager
import com.adt.adtclient.domain.model.incidentreport.Categoria
import com.adt.adtclient.domain.model.incidentreport.EstadoReporte
import com.adt.adtclient.domain.model.incidentreport.FlujoCategoria
import com.adt.adtclient.domain.model.incidentreport.Perjudicado
import com.adt.adtclient.domain.model.incidentreport.PuntoAtencionAsignado
import com.adt.adtclient.domain.model.incidentreport.TipoMultimedia
import com.adt.adtclient.domain.model.incidentreport.UbicacionReporte
import com.adt.adtclient.domain.repository.IncidentReportRepository
import com.adt.adtclient.domain.repository.PendingMediaInput
import com.adt.adtclient.domain.util.MimeTypeGuesser
import com.adt.adtclient.util.nowIsoInstant
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/**
 * Formulario de creación (secc. 3, pasos 0-1, y adjuntos que después
 * disparan pasos 2-3 dentro de [IncidentReportRepository.enviarReporte]).
 * RAPIDO muestra solo ubicación + comentario/foto mínimos; COMPLETO además
 * habilita comentario detallado y el formulario opcional de perjudicado —
 * la UI decide qué mostrar leyendo `categoria.flujo` desde la pantalla.
 *
 * Decisión de producto (2026-08-20): la categoría queda fija en "Robo" y los
 * datos del reportante ya no se piden en el formulario — se toman de la
 * sesión por placa. Ver [loadCategorias] y [prellenarReportanteDesdeSesion].
 */
class CreateIncidentReportViewModel(
    private val repository: IncidentReportRepository,
    private val locationProvider: LocationProvider,
    private val platformActions: PlatformActions,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateReportUiState())
    val uiState: StateFlow<CreateReportUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<CreateReportEvent>()
    val events = _events.asSharedFlow()

    init {
        prellenarReportanteDesdeSesion()
        loadCategorias()
    }

    /**
     * Los datos del reportante ya no se piden en el formulario (decisión de
     * producto 2026-08-20) — se toman de lo que la app ya tiene de la sesión
     * por placa, sin mostrar ningún campo editable. `SessionManager` no
     * guarda un DNI real en ningún lado del proyecto (verificado antes de
     * implementar esto): por decisión explícita del usuario,
     * `reportanteDocumentoIdentidad` usa la placa del vehículo como valor —
     * no es un documento de identidad real, es un valor que siempre existe
     * para no dejar vacío ese campo obligatorio del backend. El nombre
     * completo guardado (`getCustomerName()`) se parte por la primera
     * palabra: nombre / resto como apellido — heurística simple, no siempre
     * exacta, también decisión explícita del usuario ante la falta de un
     * campo de apellido separado en la sesión.
     */
    private fun prellenarReportanteDesdeSesion() {
        val partes = sessionManager.getCustomerName().trim().split(" ", limit = 2)
        _uiState.value = _uiState.value.copy(
            reportanteNombre = partes.getOrNull(0) ?: "",
            reportanteApellido = partes.getOrNull(1) ?: "",
            reportanteDocumentoIdentidad = sessionManager.getPlate() ?: "",
            reportanteTelefono = sessionManager.getCustomerPhone()
        )
    }

    /**
     * Paso 0: catálogo de categorías. Ya no hay picker ni pantalla de
     * selección — apenas carga el catálogo se fija sola en "Robo" (decisión
     * de producto 2026-08-20, ver doc de la clase). Si por algún motivo esa
     * categoría no está en el catálogo del backend, no se selecciona nada y
     * el formulario queda esperando (mismo comportamiento que un catálogo
     * vacío) — mejor eso que enviar bajo una categoría distinta a la pedida.
     */
    private fun loadCategorias() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(categoriasLoading = true)
            repository.getCategorias().fold(
                onSuccess = { categorias ->
                    _uiState.value = _uiState.value.copy(categorias = categorias, categoriasLoading = false)
                    categorias.firstOrNull { it.nombre.equals("Robo", ignoreCase = true) }?.let { setCategoria(it) }
                },
                onFailure = {
                    _uiState.value = _uiState.value.copy(categoriasLoading = false)
                }
            )
        }
    }

    fun setCategoria(categoria: Categoria) {
        if (_uiState.value.categoria?.id == categoria.id) return
        val actual = _uiState.value
        _uiState.value = CreateReportUiState(
            categoria = categoria,
            categorias = actual.categorias,
            adjuntos = actual.adjuntos,
            reportanteNombre = actual.reportanteNombre,
            reportanteApellido = actual.reportanteApellido,
            reportanteDocumentoIdentidad = actual.reportanteDocumentoIdentidad,
            reportanteTelefono = actual.reportanteTelefono
        )
        captureLocation()
    }

    fun onComentarioChanged(value: String) {
        _uiState.value = _uiState.value.copy(comentario = value)
    }

    // ---- Datos del reportante (api-referencia-servicios.md: obligatorios salvo el teléfono) ----
    // Sin UI que los llame desde 2026-08-20 (ver prellenarReportanteDesdeSesion) — se
    // dejan por si un futuro pedido reintroduce edición manual.

    fun onReportanteNombreChanged(value: String) {
        _uiState.value = _uiState.value.copy(reportanteNombre = value)
    }

    fun onReportanteApellidoChanged(value: String) {
        _uiState.value = _uiState.value.copy(reportanteApellido = value)
    }

    fun onReportanteDocumentoChanged(value: String) {
        _uiState.value = _uiState.value.copy(reportanteDocumentoIdentidad = value)
    }

    fun onReportanteTelefonoChanged(value: String) {
        _uiState.value = _uiState.value.copy(reportanteTelefono = value)
    }

    /** Paso 0/1: captura inicial de GPS, o reintento manual si falló/el usuario quiere refrescar. */
    fun captureLocation() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isCapturingLocation = true, locationError = null)

            if (!locationProvider.hasPermission()) {
                val granted = requestLocationPermission()
                if (!granted) {
                    _uiState.value = _uiState.value.copy(
                        isCapturingLocation = false,
                        locationError = "Sin permiso de ubicación. Actívalo para poder reportar."
                    )
                    return@launch
                }
            }

            val fix = locationProvider.getCurrentLocation()
            if (fix == null) {
                // Diferencia el motivo: con el permiso concedido, un null puede ser
                // porque el servicio de ubicación del sistema está apagado (arreglo
                // inmediato en Configuración) o porque hubo timeout esperando un fix
                // real (típicamente sin señal en interiores) — mensajes distintos
                // porque las acciones para resolverlos son distintas.
                val mensaje = if (!locationProvider.isLocationServiceEnabled()) {
                    "La ubicación está desactivada en tu dispositivo. Activala en Configuración > Ubicación e intentá de nuevo."
                } else {
                    "No pudimos obtener una posición todavía (sin señal de GPS/red). Probá salir a un lugar más despejado, esperar unos segundos y reintentar, o ajustar el pin manualmente."
                }
                _uiState.value = _uiState.value.copy(
                    isCapturingLocation = false,
                    locationError = mensaje
                )
                return@launch
            }

            _uiState.value = _uiState.value.copy(
                isCapturingLocation = false,
                locationError = null,
                ubicacion = UbicacionReporte(
                    latitud = fix.latitud,
                    longitud = fix.longitud,
                    precisionMetros = fix.precisionMetros,
                    ajustadaManualmente = false,
                    fechaCapturaIso = nowIsoInstant()
                ),
                // secc. 3 paso 1: sugerir ajuste manual cuando la precisión es mala (>100 m orientativo).
                sugerirAjusteManual = (fix.precisionMetros ?: 0.0) > 100.0
            )
        }
    }

    private suspend fun requestLocationPermission(): Boolean = suspendCancellableCoroutine { cont ->
        locationProvider.requestPermission { granted -> if (cont.isActive) cont.resume(granted) }
    }

    /** El usuario arrastró el pin a mano — coordenadas finales + flag en true (secc. 3 paso 1). */
    fun onUbicacionAjustadaManualmente(latitud: Double, longitud: Double) {
        val actual = _uiState.value.ubicacion ?: return
        _uiState.value = _uiState.value.copy(
            ubicacion = actual.copy(latitud = latitud, longitud = longitud, ajustadaManualmente = true),
            sugerirAjusteManual = false
        )
    }

    // ---- Perjudicado (opcional, solo flujo COMPLETO — secc. 1 principio 2 / secc. 3) ----

    fun addPerjudicado() {
        _uiState.value = _uiState.value.copy(perjudicados = _uiState.value.perjudicados + Perjudicado())
    }

    fun updatePerjudicado(index: Int, perjudicado: Perjudicado) {
        val current = _uiState.value.perjudicados.toMutableList()
        if (index !in current.indices) return
        current[index] = perjudicado
        _uiState.value = _uiState.value.copy(perjudicados = current)
    }

    fun removePerjudicado(index: Int) {
        val current = _uiState.value.perjudicados.toMutableList()
        if (index !in current.indices) return
        current.removeAt(index)
        _uiState.value = _uiState.value.copy(perjudicados = current)
    }

    // ---- Multimedia (secc. 3 paso 2) ----

    fun addPhotoFromCamera() = addMedia(TipoMultimedia.FOTO) { platformActions.takePhoto(it) }
    fun addPhotoFromGallery() = addMedia(TipoMultimedia.FOTO) { platformActions.pickImage(it) }
    fun addVideoFromCamera() = addMedia(TipoMultimedia.VIDEO) { platformActions.takeVideo(it) }
    fun addVideoFromGallery() = addMedia(TipoMultimedia.VIDEO) { platformActions.pickVideo(it) }
    fun addAudioRecording() = addMedia(TipoMultimedia.AUDIO) { platformActions.recordAudio(it) }
    // Fallback si el dispositivo no tiene una app grabadora de sonido instalada
    // (común en emuladores) — elegir un audio ya existente.
    fun addAudioFromFiles() = addMedia(TipoMultimedia.AUDIO) { platformActions.pickAudio(it) }

    /**
     * `launcher` invoca el picker/cámara/grabadora nativa correspondiente y entrega
     * un uri/path local (o null si el usuario canceló). El resto lo hace
     * [agregarDesdeRuta] — ver ahí.
     */
    private fun addMedia(tipo: TipoMultimedia, launcher: ((String?) -> Unit) -> Unit) {
        val onResult: (String?) -> Unit = onResult@{ path ->
            if (path == null) return@onResult
            viewModelScope.launch { agregarDesdeRuta(tipo, path) }
        }
        launcher(onResult)
    }

    /**
     * Punto de entrada público para evidencia que ya llega capturada desde otra
     * pantalla (`CapturarEvidenciaScreen`, viewfinder en vivo o su galería) — a
     * diferencia de [addMedia], acá no se invoca ningún picker/cámara nativo, el
     * path local ya existe.
     */
    fun addEvidenciaPrecapturada(tipo: TipoMultimedia, path: String) {
        viewModelScope.launch { agregarDesdeRuta(tipo, path) }
    }

    /**
     * Para video/audio también se consulta la duración (secc. 3 paso 2:
     * `duracionSegundos`, "si aplica") — queda en null para fotos y para lo que la
     * plataforma no pueda determinar. También arma la miniatura para el preview: la
     * foto usa su propio archivo (Coil lo carga directo), el video extrae un frame
     * real, el audio no tiene miniatura (se muestra con un ícono fijo en la UI).
     *
     * `tamanoBytes` NO se espera acá — leerlo implica traer el archivo entero
     * codificado en base64 (`MediaBytesReader`, un video puede pesar varios MB),
     * algo que hecho antes de mostrar el adjunto volvía notoriamente lenta la
     * llegada a esta pantalla desde la cámara. El adjunto se agrega al estado de
     * inmediato con `tamanoBytes = 0L` y se completa después, en segundo plano.
     */
    private suspend fun agregarDesdeRuta(tipo: TipoMultimedia, path: String) {
        val nombre = path.substringAfterLast('/').ifBlank { "adjunto" }
        val duracion = if (tipo != TipoMultimedia.FOTO) obtenerDuracion(path) else null
        val thumbnail = when (tipo) {
            TipoMultimedia.FOTO -> path
            TipoMultimedia.VIDEO -> obtenerMiniaturaVideo(path)
            TipoMultimedia.AUDIO -> null
        }
        val input = PendingMediaInput(
            tipo = tipo,
            localPath = path,
            mimeType = MimeTypeGuesser.guess(path),
            tamanoBytes = 0L,
            duracionSegundos = duracion,
            nombreArchivoOriginal = nombre
        )
        val index = _uiState.value.adjuntos.size
        _uiState.value = _uiState.value.copy(
            adjuntos = _uiState.value.adjuntos + AdjuntoUi(input, thumbnailPath = thumbnail)
        )

        viewModelScope.launch {
            val bytes = MediaBytesReader.readBytes(platformActions, path)
            val actuales = _uiState.value.adjuntos
            val actual = actuales.getOrNull(index) ?: return@launch
            if (actual.input.localPath != path) return@launch
            val actualizados = actuales.toMutableList()
            actualizados[index] = actual.copy(input = actual.input.copy(tamanoBytes = bytes?.size?.toLong() ?: 0L))
            _uiState.value = _uiState.value.copy(adjuntos = actualizados)
        }
    }

    private suspend fun obtenerDuracion(path: String): Int? = suspendCancellableCoroutine { cont ->
        platformActions.getMediaDurationSeconds(path) { duracion -> if (cont.isActive) cont.resume(duracion) }
    }

    private suspend fun obtenerMiniaturaVideo(path: String): String? = suspendCancellableCoroutine { cont ->
        platformActions.generateVideoThumbnail(path) { thumb -> if (cont.isActive) cont.resume(thumb) }
    }

    fun removeMedia(index: Int) {
        val current = _uiState.value.adjuntos.toMutableList()
        if (index !in current.indices) return
        current.removeAt(index)
        _uiState.value = _uiState.value.copy(adjuntos = current)
    }

    // ---- Envío ----

    fun canSubmit(): Boolean {
        val state = _uiState.value
        state.categoria ?: return false
        if (state.ubicacion == null) return false
        // La evidencia es obligatoria siempre, sin importar lo que pida la
        // categoría — decisión de producto, no viene del backend.
        if (state.adjuntos.isEmpty()) return false
        // Obligatorios por contrato de la API (api-referencia-servicios.md,
        // POST /reportes) — el teléfono queda afuera, es el único opcional.
        if (state.reportanteNombre.isBlank()) return false
        if (state.reportanteApellido.isBlank()) return false
        if (state.reportanteDocumentoIdentidad.isBlank()) return false
        return !state.isSubmitting
    }

    fun submit() {
        val state = _uiState.value
        val categoria = state.categoria ?: return
        if (!canSubmit()) return

        viewModelScope.launch {
            _uiState.value = state.copy(isSubmitting = true, submitError = null)

            val localId = repository.crearBorrador(
                categoria = categoria,
                comentario = state.comentario.takeIf { it.isNotBlank() },
                ubicacion = state.ubicacion,
                reportanteNombre = state.reportanteNombre.trim(),
                reportanteApellido = state.reportanteApellido.trim(),
                reportanteDocumentoIdentidad = state.reportanteDocumentoIdentidad.trim(),
                reportanteTelefono = state.reportanteTelefono.takeIf { it.isNotBlank() },
                perjudicados = state.perjudicados,
                adjuntosLocalPaths = state.adjuntos.map { it.input }
            )

            repository.enviarReporte(localId).fold(
                onSuccess = { borrador ->
                    _uiState.value = CreateReportUiState()
                    _events.emit(
                        CreateReportEvent.Enviado(
                            codigoSeguimiento = borrador.codigoSeguimiento ?: "",
                            categoriaNombre = borrador.categoriaNombre,
                            estadoServidor = borrador.estadoServidor,
                            puntoAtencionAsignado = borrador.puntoAtencionAsignado
                        )
                    )
                },
                onFailure = { error ->
                    // El borrador ya quedó guardado en la cola local con este localId — el
                    // worker de sync lo reintentará solo (secc. 4). Se avisa igual ahora.
                    _uiState.value = _uiState.value.copy(isSubmitting = false, submitError = error.message)
                    _events.emit(CreateReportEvent.GuardadoLocalPendiente)
                }
            )
        }
    }
}

data class CreateReportUiState(
    val categoria: Categoria? = null,
    // Catálogo para el picker inline de categoría al inicio del formulario
    // (ver CategoriaSection en CreateIncidentReportScreen) — ya no hay una
    // pantalla de selección separada en el flujo que arranca desde
    // "Capturar evidencia".
    val categorias: List<Categoria> = emptyList(),
    val categoriasLoading: Boolean = false,
    val comentario: String = "",
    val ubicacion: UbicacionReporte? = null,
    val isCapturingLocation: Boolean = false,
    val locationError: String? = null,
    val sugerirAjusteManual: Boolean = false,
    val reportanteNombre: String = "",
    val reportanteApellido: String = "",
    val reportanteDocumentoIdentidad: String = "",
    val reportanteTelefono: String = "",
    val perjudicados: List<Perjudicado> = emptyList(),
    val adjuntos: List<AdjuntoUi> = emptyList(),
    val isSubmitting: Boolean = false,
    val submitError: String? = null
) {
    val mostrarPerjudicado: Boolean get() = categoria?.flujo == FlujoCategoria.COMPLETO
    val mostrarComentarioDetallado: Boolean get() = categoria?.flujo == FlujoCategoria.COMPLETO
}

/** Un adjunto en el formulario + su miniatura de preview (solo UI, no viaja al backend). */
data class AdjuntoUi(
    val input: PendingMediaInput,
    val thumbnailPath: String? = null
)

sealed class CreateReportEvent {
    data class Enviado(
        val codigoSeguimiento: String,
        val categoriaNombre: String,
        val estadoServidor: EstadoReporte?,
        val puntoAtencionAsignado: PuntoAtencionAsignado?
    ) : CreateReportEvent()
    object GuardadoLocalPendiente : CreateReportEvent()
}
