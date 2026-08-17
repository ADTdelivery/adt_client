package com.adt.adtclient.feature.tracking.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adt.adtclient.core.network.ApiException
import com.adt.adtclient.core.platform.ReverseGeocoder
import com.adt.adtclient.core.storage.SessionManager
import com.adt.adtclient.domain.model.VehiclePosition
import com.adt.adtclient.domain.usecase.TraccarUseCase
import com.adt.adtclient.util.nowEpochMillis
import com.adt.adtclient.util.parseIsoInstantToEpochMillis
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

private const val ROUTE_WINDOW_MS = 10 * 60 * 1000L // "recorrido reciente (últimos 10 min)" pedido en el rediseño
private const val ONLINE_THRESHOLD_MS = 45_000L // sin mensajes del socket por más de esto -> badge "Sin conexión"
private const val GEOCODE_MIN_DISTANCE_M = 40.0 // no re-geocodificar por cada metro, solo si se movió lo suficiente
private const val TOAST_THROTTLE_MS = 5_000L

/**
 * Réplica enriquecida del ViewModel original: `traccarUseCase(plate)` sigue
 * encadenando los tres pasos (credenciales → login en Traccar → socket, ver
 * TraccarUseCase), pero ahora además arma el `VehicleUiState` completo que
 * pide el rediseño (velocidad, rumbo, encendido, satélites, dirección
 * geocodificada, recorrido reciente, etc.) y lo mantiene "vivo" con un
 * ticker de 1s para que "Actualizado hace Xs" y "Detenido hace Xs" avancen
 * aunque no llegue ninguna posición nueva.
 *
 * Todo el estado mutable (última posición, puntos de ruta, dirección
 * geocodificada, etc.) vive como variables de instancia tocadas SOLO desde
 * el único `collect` del flujo combinado (posiciones + ticker) — nunca hay
 * dos corrutinas escribiéndolas a la vez, así que no hace falta un Mutex.
 */
class VehicleTrackingViewModel(
    private val traccarUseCase: TraccarUseCase,
    private val sessionManager: SessionManager,
    private val reverseGeocoder: ReverseGeocoder
) : ViewModel() {

    private val _uiState = MutableStateFlow(VehicleUiState())
    val uiState: StateFlow<VehicleUiState> = _uiState.asStateFlow()

    // Evento de una sola vez con el resumen del evento recibido del socket,
    // throttleado — ver notifySocketEvent. Mismo propósito que antes: dejar
    // un comprobante visual (toast) de que el WebSocket sigue vivo.
    private val _socketEvent = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val socketEvent: SharedFlow<String> = _socketEvent.asSharedFlow()

    private var vehicleName: String = ""
    private var lastPosition: VehiclePosition? = null
    private val routePoints = mutableListOf<Pair<Long, RoutePoint>>() // epochMs de recepción local, punto
    private var lastGeocodedLocation: Pair<Double, Double>? = null
    private var address: String? = null
    private var geocodeJob: Job? = null
    private var stoppedSinceMs: Long? = null
    private var lastFixTimeMs: Long? = null
    private var lastReceivedAtMs: Long = 0L
    private var lastToastAtMs: Long = 0L

    private sealed interface Event {
        data class NewPositions(val positions: List<VehiclePosition>) : Event
        data object Tick : Event
    }

    init {
        viewModelScope.launch {
            val plate = sessionManager.getPlate()
            if (plate.isNullOrBlank()) {
                _uiState.value = VehicleUiState(
                    isLoading = false,
                    errorMessage = "No se encontró la placa de tu vehículo"
                )
                return@launch
            }
            vehicleName = "Mototaxi $plate"

            val positionsEvents: Flow<Event> = traccarUseCase(plate).map { Event.NewPositions(it) }
            val tickerEvents: Flow<Event> = tickerFlow().map { Event.Tick }

            merge(positionsEvents, tickerEvents)
                .catch { e ->
                    _uiState.value = VehicleUiState(
                        isLoading = false,
                        errorMessage = (e as? ApiException)?.message ?: e.message ?: "No se pudo conectar al rastreo GPS"
                    )
                }
                .collect { event ->
                    when (event) {
                        is Event.NewPositions -> handleNewPositions(event.positions)
                        Event.Tick -> handleTick()
                    }
                }
        }
    }

    private fun tickerFlow(): Flow<Unit> = flow {
        while (true) {
            delay(1_000)
            emit(Unit)
        }
    }

    private fun handleNewPositions(positions: List<VehiclePosition>) {
        // El usuario Traccar de las credenciales solo tiene permiso sobre su
        // propio device_id (API-traccar-credentials.md, sección 6.3), así
        // que la lista siempre trae como mucho un vehículo — se toma el
        // primero, no hace falta filtrar por deviceId.
        val position = positions.firstOrNull() ?: return
        lastPosition = position

        val nowMs = nowEpochMillis()
        lastReceivedAtMs = nowMs
        lastFixTimeMs = parseIsoInstantToEpochMillis(position.fixTime)

        // Recorrido reciente: se marca con el momento de RECEPCIÓN local (no
        // fixTime) para no depender de que el reloj del GPS esté bien
        // sincronizado — "últimos 10 min" es una ventana de UI.
        routePoints.add(nowMs to RoutePoint(position.lat, position.lng))
        val cutoff = nowMs - ROUTE_WINDOW_MS
        routePoints.removeAll { it.first < cutoff }

        // "Detenido hace Xs": arranca a contar cuando motion pasa de true a
        // false, se resetea apenas vuelve a moverse.
        val isMoving = position.isMoving ?: false
        stoppedSinceMs = if (isMoving) null else (stoppedSinceMs ?: nowMs)

        maybeReverseGeocode(position)
        publishState(position)
        notifySocketEvent(position)
    }

    private fun handleTick() {
        // Sin posición todavía: nada que refrescar (se sigue mostrando Loading/Error).
        lastPosition?.let { publishState(it) }
    }

    private fun maybeReverseGeocode(position: VehiclePosition) {
        val last = lastGeocodedLocation
        val movedEnough = last == null ||
            haversineMeters(last.first, last.second, position.lat, position.lng) > GEOCODE_MIN_DISTANCE_M
        if (!movedEnough) return

        lastGeocodedLocation = position.lat to position.lng
        geocodeJob?.cancel()
        geocodeJob = viewModelScope.launch {
            address = reverseGeocoder.reverseGeocode(position.lat, position.lng)
            // La posición pudo haber cambiado mientras se resolvía la
            // geocodificación (I/O de red/servicio del sistema) — se
            // republica con la ÚLTIMA posición conocida, no con `position`,
            // para no pisar un movimiento más reciente con datos viejos.
            lastPosition?.let { publishState(it) }
        }
    }

    private fun publishState(position: VehiclePosition) {
        val nowMs = nowEpochMillis()
        val fixMs = lastFixTimeMs ?: nowMs
        val isOnline = (nowMs - lastReceivedAtMs) < ONLINE_THRESHOLD_MS

        _uiState.value = VehicleUiState(
            isLoading = false,
            errorMessage = null,
            vehicleName = vehicleName,
            latitude = position.lat,
            longitude = position.lng,
            speed = position.speedKmh,
            course = position.course,
            accuracy = position.accuracy,
            fixTime = position.fixTime,
            isMoving = position.isMoving ?: false,
            ignition = position.ignition,
            satellites = position.satellites,
            address = address,
            odometer = position.odometerMeters,
            distance = position.distanceMeters,
            totalDistance = position.totalDistanceMeters,
            engineHours = position.engineHoursMs,
            battery = position.battery,
            power = position.power,
            routePoints = routePoints.map { it.second },
            hasPosition = true,
            isOnline = isOnline,
            isPositionValid = position.isValid,
            lastUpdateAgoText = formatElapsed(nowMs - fixMs),
            stoppedDurationText = stoppedSinceMs?.let { formatDuration(nowMs - it) }
        )
    }

    private fun notifySocketEvent(position: VehiclePosition) {
        val now = nowEpochMillis()
        if (now - lastToastAtMs < TOAST_THROTTLE_MS) return
        lastToastAtMs = now
        _socketEvent.tryEmit(
            "📡 WebSocket: ${position.speedKmh.toInt()} km/h · " +
                "(${position.lat.short()}, ${position.lng.short()})"
        )
    }

    // Trunca a ~4 decimales sin depender de String.format/DecimalFormat (no
    // disponibles en commonMain de forma multiplataforma).
    private fun Double.short(): String {
        val text = toString()
        val dot = text.indexOf('.')
        return if (dot == -1) text else text.substring(0, minOf(text.length, dot + 5))
    }

    private fun haversineMeters(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
        val r = 6_371_000.0
        val dLat = (lat2 - lat1) * PI / 180
        val dLng = (lng2 - lng1) * PI / 180
        val a = sin(dLat / 2).pow(2) + cos(lat1 * PI / 180) * cos(lat2 * PI / 180) * sin(dLng / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }
}
