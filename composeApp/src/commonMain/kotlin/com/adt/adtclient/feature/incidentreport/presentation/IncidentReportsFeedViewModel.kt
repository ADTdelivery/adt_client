package com.adt.adtclient.feature.incidentreport.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adt.adtclient.core.platform.LocationProvider
import com.adt.adtclient.domain.model.incidentreport.EstadoReporte
import com.adt.adtclient.domain.model.incidentreport.ReporteResumen
import com.adt.adtclient.domain.repository.IncidentReportRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

private const val PAGE_SIZE = 20

// La vista "Mapa" no pagina (no hay scroll que dispare "cargar más") — trae
// de una sola vez un lote más grande para tener suficientes pines, con un
// tope razonable en vez de traer literalmente todo el sistema.
private const val MAP_PAGE_SIZE = 200

enum class FeedModo { TODOS, CERCA_DE_MI, MAPA }

data class FeedUiState(
    val modo: FeedModo = FeedModo.TODOS,
    val estadoFiltro: EstadoReporte? = null,
    val radioKm: Double = 5.0,
    val reportes: List<ReporteResumen> = emptyList(),
    val categoriasPorId: Map<Int, String> = emptyMap(),
    val pagina: Int = 0,
    val hayMasPaginas: Boolean = false,
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val error: String? = null
)

/**
 * Feed público de reportes (api-referencia-servicios.md: `GET /reportes`,
 * `GET /reportes/cercanos`) — reemplaza a la vieja cola local "Mis reportes"
 * (sacada por decisión del usuario, ver memoria del proyecto): esto es real,
 * viene del servidor, y muestra los reportes de todo el sistema, no solo los
 * que mandó este dispositivo. Sin datos personales (ver [ReporteResumen]).
 */
class IncidentReportsFeedViewModel(
    private val repository: IncidentReportRepository,
    private val locationProvider: LocationProvider
) : ViewModel() {

    private val _uiState = MutableStateFlow(FeedUiState())
    val uiState: StateFlow<FeedUiState> = _uiState.asStateFlow()

    init {
        cargarCategorias()
        cargar(reiniciar = true)
    }

    private fun cargarCategorias() {
        viewModelScope.launch {
            repository.getCategorias(forceRefresh = false).onSuccess { categorias ->
                _uiState.value = _uiState.value.copy(categoriasPorId = categorias.associate { it.id to it.nombre })
            }
        }
    }

    fun setModo(modo: FeedModo) {
        if (_uiState.value.modo == modo) return
        _uiState.value = _uiState.value.copy(modo = modo)
        cargar(reiniciar = true)
    }

    fun setEstadoFiltro(estado: EstadoReporte?) {
        if (_uiState.value.estadoFiltro == estado) return
        _uiState.value = _uiState.value.copy(estadoFiltro = estado)
        cargar(reiniciar = true)
    }

    fun setRadioKm(km: Double) {
        if (_uiState.value.radioKm == km) return
        _uiState.value = _uiState.value.copy(radioKm = km)
        if (_uiState.value.modo == FeedModo.CERCA_DE_MI) cargar(reiniciar = true)
    }

    fun retry() = cargar(reiniciar = true)

    fun loadNextPage() {
        val state = _uiState.value
        if (state.isLoading || state.isLoadingMore || !state.hayMasPaginas) return
        cargar(reiniciar = false)
    }

    private fun cargar(reiniciar: Boolean) {
        viewModelScope.launch {
            val state = _uiState.value
            val pagina = if (reiniciar) 0 else state.pagina + 1
            _uiState.value = if (reiniciar) {
                state.copy(isLoading = true, error = null, pagina = 0)
            } else {
                state.copy(isLoadingMore = true, error = null)
            }

            val estados = state.estadoFiltro?.let { listOf(it) } ?: emptyList()

            val resultado = when (state.modo) {
                FeedModo.TODOS -> repository.listarReportes(estados = estados, page = pagina, size = PAGE_SIZE, sort = listOf("fechaCreacion,desc"))
                FeedModo.MAPA -> repository.listarReportes(estados = estados, page = 0, size = MAP_PAGE_SIZE, sort = listOf("fechaCreacion,desc"))
                FeedModo.CERCA_DE_MI -> {
                    val ubicacion = obtenerUbicacion()
                    if (ubicacion == null) {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            isLoadingMore = false,
                            error = "No pudimos obtener tu ubicación. Activá el GPS e intentá de nuevo."
                        )
                        return@launch
                    }
                    repository.listarReportesCercanos(
                        latitud = ubicacion.latitud,
                        longitud = ubicacion.longitud,
                        radioKm = state.radioKm,
                        estados = estados,
                        page = pagina,
                        size = PAGE_SIZE
                    )
                }
            }

            resultado.fold(
                onSuccess = { pagina2 ->
                    val actual = _uiState.value
                    _uiState.value = actual.copy(
                        reportes = if (reiniciar) pagina2.contenido else actual.reportes + pagina2.contenido,
                        pagina = pagina2.pagina,
                        hayMasPaginas = pagina2.hayMasPaginas,
                        isLoading = false,
                        isLoadingMore = false,
                        error = null
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isLoadingMore = false,
                        error = error.message ?: "No se pudieron cargar los reportes."
                    )
                }
            )
        }
    }

    private suspend fun obtenerUbicacion(): com.adt.adtclient.core.platform.GeoLocation? {
        if (!locationProvider.hasPermission()) {
            val granted = suspendCancellableCoroutine { cont ->
                locationProvider.requestPermission { granted -> if (cont.isActive) cont.resume(granted) }
            }
            if (!granted) return null
        }
        return locationProvider.getCurrentLocation()
    }
}
