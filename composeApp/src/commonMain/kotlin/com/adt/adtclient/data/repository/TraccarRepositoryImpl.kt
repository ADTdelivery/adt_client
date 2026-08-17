package com.adt.adtclient.data.repository

import com.adt.adtclient.core.network.ApiErrorCodes
import com.adt.adtclient.core.network.ApiException
import com.adt.adtclient.core.network.ApiResponse
import com.adt.adtclient.data.dto.TraccarCredentialsDto
import com.adt.adtclient.data.dto.TraccarSocketMessageDto
import com.adt.adtclient.data.dto.toDomain
import com.adt.adtclient.data.remote.ApiService
import com.adt.adtclient.data.remote.TraccarSocketDataSource
import com.adt.adtclient.domain.model.TraccarCredentials
import com.adt.adtclient.domain.model.VehiclePosition
import com.adt.adtclient.domain.repository.TraccarRepository
import io.ktor.client.HttpClient
import io.ktor.client.request.forms.submitForm
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import io.ktor.http.Parameters
import io.ktor.http.isSuccess
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.serialization.json.Json

private const val TRACCAR_SESSION_PATH = "api/session"

/**
 * `apiService` habla con el backend Odoo (mismo host/Bearer token que el
 * resto de la app) solo para el paso 1 (pedir credenciales, ver
 * API-traccar-credentials.md). `traccarHttpClient` es el cliente aparte con
 * cookies habilitadas (ver createTraccarHttpClient) para los pasos 2 y 3
 * (login + socket), que hablan directo con el servidor Traccar de
 * `credentials.traccarUrl` — dinámico, no un host fijo de este proyecto.
 */
class TraccarRepositoryImpl(
    private val apiService: ApiService,
    private val traccarHttpClient: HttpClient,
    private val socketDataSource: TraccarSocketDataSource
) : TraccarRepository {

    private val json = Json { ignoreUnknownKeys = true; coerceInputValues = true }

    // Lee el body crudo una sola vez y decodifica a mano en vez de `.body()`
    // directo — un 401/403/404 real (ver sección 5 de API-traccar-credentials.md)
    // igual trae el envelope JSON esperado y se resuelve con el código/mensaje
    // reales del backend, pero si por lo que sea el body no matchea (otro
    // formato de error, página HTML de un proxy, etc.) esto lo trata como
    // error igual en vez de dejar `success` en su default y seguir de largo
    // como si hubiera credenciales válidas — mismo patrón que
    // IncidentReportApiService.toMobileResult().
    override suspend fun fetchCredentials(plate: String): TraccarCredentials {
        val response = apiService.getTraccarCredentials(plate)
        val rawBody = runCatching { response.bodyAsText() }.getOrDefault("")
        println("[Traccar] GET traccar-credentials?plate=$plate -> status=${response.status.value}")
        println("[Traccar] body crudo: $rawBody")

        val parsed = runCatching {
            json.decodeFromString<ApiResponse<TraccarCredentialsDto>>(rawBody)
        }.getOrNull()

        if (parsed == null || !parsed.success || !response.status.isSuccess()) {
            throw ApiException(
                code = parsed?.error?.code ?: codeForStatus(response.status),
                message = parsed?.error?.message
                    ?: "No se pudieron obtener las credenciales de rastreo (HTTP ${response.status.value})"
            )
        }

        return parsed.data?.toDomain()
            ?: throw ApiException(ApiErrorCodes.INTERNAL_ERROR, "Respuesta vacía")
    }

    override suspend fun login(credentials: TraccarCredentials) {
        val response = traccarHttpClient.submitForm(
            url = "${credentials.traccarUrl}/$TRACCAR_SESSION_PATH",
            formParameters = Parameters.build {
                append("email", credentials.email)
                append("password", credentials.password)
            }
        )
        // Traccar responde 401 (body vacío) si el email/password no son
        // válidos — sin este chequeo, el error se ignoraba en silencio y el
        // flujo seguía directo a abrir el socket sin sesión, mostrando el
        // mapa vacío para siempre en vez de un error.
        if (!response.status.isSuccess()) {
            throw ApiException(
                code = "TRACCAR_LOGIN_FAILED",
                message = "No se pudo iniciar sesión en el servidor de rastreo (HTTP ${response.status.value})"
            )
        }
    }

    override fun observeVehiclePositions(wsUrl: String): Flow<List<VehiclePosition>> =
        socketDataSource.observe(wsUrl)
            .mapNotNull { raw -> parsePositions(raw) }
            .filter { it.isNotEmpty() }

    // Evita JSON vacío ("{}", keep-alives) y mensajes sin "positions" (p. ej.
    // solo "devices") — mismo criterio que TraccarRepositoryImpl.observeLocations
    // en adt_capture, acá resuelto por deserialización en vez de inspección
    // manual de JSONObject. No hace falta filtrar por deviceId acá: el
    // usuario Traccar de las credenciales solo tiene permiso sobre su propio
    // dispositivo (sección 6.3 de API-traccar-credentials.md).
    private fun parsePositions(raw: String): List<VehiclePosition>? {
        if (raw.isBlank() || raw == "{}") return null

        return runCatching { json.decodeFromString<TraccarSocketMessageDto>(raw) }
            .getOrNull()
            ?.positions
            // Ya no se descarta por `!valid` (ver comentario en
            // VehiclePosition.isValid) — solo se ignora lo que Traccar
            // mismo marca `outdated` (superado por una posición más
            // reciente en el propio mensaje).
            ?.filter { !it.outdated }
            ?.map { pos ->
                VehiclePosition(
                    deviceId = pos.deviceId,
                    lat = pos.latitude,
                    lng = pos.longitude,
                    altitude = pos.altitude,
                    // Traccar manda `speed` en NUDOS (fijo por protocolo, no
                    // configurable) — se convierte a km/h acá, una sola vez,
                    // para que el resto de la app nunca tenga que acordarse
                    // de la unidad original.
                    speedKmh = pos.speed * KNOTS_TO_KMH,
                    course = pos.course.toFloat(),
                    accuracy = pos.accuracy,
                    fixTime = pos.fixTime,
                    isMoving = pos.attributes.motion,
                    ignition = pos.attributes.ignition,
                    satellites = pos.attributes.sat,
                    odometerMeters = pos.attributes.odometer,
                    distanceMeters = pos.attributes.distance,
                    totalDistanceMeters = pos.attributes.totalDistance,
                    engineHoursMs = pos.attributes.hours,
                    battery = pos.attributes.battery,
                    power = pos.attributes.power,
                    isValid = pos.valid
                )
            }
    }

    private companion object {
        const val KNOTS_TO_KMH = 1.852
    }

    // Fallback solo para cuando el body de error no se pudo parsear como el
    // envelope esperado — con envelope válido siempre gana `parsed.error.code`.
    private fun codeForStatus(status: HttpStatusCode): String = when (status.value) {
        401 -> ApiErrorCodes.UNAUTHORIZED
        403 -> ApiErrorCodes.FORBIDDEN
        404 -> ApiErrorCodes.NOT_FOUND
        422 -> ApiErrorCodes.VALIDATION_ERROR
        else -> ApiErrorCodes.INTERNAL_ERROR
    }
}
