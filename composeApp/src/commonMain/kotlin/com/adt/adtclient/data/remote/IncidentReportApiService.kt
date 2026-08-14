package com.adt.adtclient.data.remote

import com.adt.adtclient.core.network.MobileApiResult
import com.adt.adtclient.core.network.NetworkConstants
import com.adt.adtclient.data.dto.CategoriaDto
import com.adt.adtclient.data.dto.CrearReporteRequestDto
import com.adt.adtclient.data.dto.CrearReporteResponseDto
import com.adt.adtclient.data.dto.MobileErrorBodyDto
import com.adt.adtclient.data.dto.MultimediaConfirmarRequestDto
import com.adt.adtclient.data.dto.MultimediaConfirmarResponseDto
import com.adt.adtclient.data.dto.MultimediaUrlRequestDto
import com.adt.adtclient.data.dto.MultimediaUrlResultItemDto
import com.adt.adtclient.data.dto.ReportesPageDto
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.client.statement.request
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.serialization.json.Json

/**
 * Reportes de incidentes (app del vecino, rutas api mobile,
 * app-logica-movil-kmp.md). Backend DISTINTO al resto de la app — por eso
 * recibe un [HttpClient] propio ([com.adt.adtclient.core.network.createIncidentReportHttpClient]),
 * apuntando a [NetworkConstants.MOBILE_BASE_URL] y sin ningún header de
 * sesión del backend de préstamos (ver ese factory para el porqué).
 *
 * Usa códigos HTTP reales (401/404/422/...) en vez del flag `success` de
 * [com.adt.adtclient.core.network.ApiResponse] que usa el resto de la app —
 * de ahí [MobileApiResult] en lugar de deserializar directo con `.body()`.
 */
class IncidentReportApiService(private val httpClient: HttpClient) {

    private val json = Json { ignoreUnknownKeys = true; coerceInputValues = true }

    /**
     * Lee el body crudo una sola vez (con `body<T>()` no se puede: si falla el
     * parseo el canal ya está consumido y no hay forma de inspeccionar qué
     * llegó realmente) y decodifica a mano. Nunca deja escapar una excepción
     * de serialización sin capturar — un 200/201 con un body que no matchea
     * el DTO esperado se convierte en un [MobileApiResult.Failure] con el
     * body crudo (recortado) en el mensaje, y siempre se imprime completo por
     * consola con el tag [IncidentReport] para poder diagnosticarlo.
     */
    private suspend inline fun <reified T> HttpResponse.toMobileResult(): MobileApiResult<T> {
        val rawBody = runCatching { bodyAsText() }.getOrDefault("")
        println("[IncidentReport] ${request.method.value} ${request.url} -> status=${status.value}")
        println("[IncidentReport] body crudo: $rawBody")

        if (status.isSuccess()) {
            val parsed = runCatching { json.decodeFromString<T>(rawBody) }
            return parsed.fold(
                onSuccess = { MobileApiResult.Success(it) },
                onFailure = { e ->
                    println("[IncidentReport] status=${status.value} pero no se pudo parsear como ${T::class.simpleName}: ${e.message}")
                    MobileApiResult.Failure(
                        status.value,
                        MobileErrorBodyDto(message = "Respuesta inesperada del servidor: ${rawBody.take(300)}")
                    )
                }
            )
        }

        val errorBody = runCatching { json.decodeFromString<MobileErrorBodyDto>(rawBody) }.getOrNull()
        return MobileApiResult.Failure(status.value, errorBody)
    }

    suspend fun getCategorias(): MobileApiResult<List<CategoriaDto>> =
        httpClient.get(NetworkConstants.MOBILE_CATEGORIAS).toMobileResult()

    suspend fun crearReporte(request: CrearReporteRequestDto): MobileApiResult<CrearReporteResponseDto> =
        httpClient.post(NetworkConstants.MOBILE_REPORTES) {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.toMobileResult()

    // El backend real devuelve un array plano, uno por archivo pedido — no un
    // objeto envolvente (confirmado 2026-08-09, ver MultimediaUrlResultItemDto).
    suspend fun solicitarUrlsMultimedia(
        reporteId: String,
        request: MultimediaUrlRequestDto
    ): MobileApiResult<List<MultimediaUrlResultItemDto>> =
        httpClient.post(NetworkConstants.mobileReporteMultimediaUrls(reporteId)) {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.toMobileResult()

    suspend fun confirmarMultimedia(
        reporteId: String,
        request: MultimediaConfirmarRequestDto
    ): MobileApiResult<MultimediaConfirmarResponseDto> =
        httpClient.post(NetworkConstants.mobileReporteMultimediaConfirmar(reporteId)) {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.toMobileResult()

    // ---- Feed público: GET /reportes y GET /reportes/cercanos ----
    // Ambos devuelven la misma forma de página (ver ReportesPageDto). `estados`
    // es repetible (Ktor manda un `parameter()` por valor como query params
    // repetidos, que es lo que espera Spring para un array en un @RequestParam).

    suspend fun getReportes(
        estados: List<String> = emptyList(),
        page: Int = 0,
        size: Int = 20,
        sort: List<String> = emptyList()
    ): MobileApiResult<ReportesPageDto> =
        httpClient.get(NetworkConstants.MOBILE_REPORTES) {
            estados.forEach { parameter("estados", it) }
            parameter("page", page)
            parameter("size", size)
            sort.forEach { parameter("sort", it) }
        }.toMobileResult()

    suspend fun getReportesCercanos(
        latitud: Double,
        longitud: Double,
        radioKm: Double,
        estados: List<String> = emptyList(),
        page: Int = 0,
        size: Int = 20
    ): MobileApiResult<ReportesPageDto> =
        httpClient.get(NetworkConstants.MOBILE_REPORTES_CERCANOS) {
            parameter("latitud", latitud)
            parameter("longitud", longitud)
            parameter("radioKm", radioKm)
            estados.forEach { parameter("estados", it) }
            parameter("page", page)
            parameter("size", size)
        }.toMobileResult()
}
