package com.adt.adtclient.core.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.header
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/**
 * Cliente HTTP dedicado al backend de reportes de incidentes
 * (app-logica-movil-kmp.md, rutas api mobile). Deliberadamente separado
 * del cliente principal ([createHttpClient]): apunta a otro host
 * ([NetworkConstants.MOBILE_BASE_URL], todavía por confirmar) y no debe
 * llevar el Bearer/cookie de sesión ni los headers de dispositivo del
 * backend de préstamos — el único header propio es la API key de app fija
 * (secc. 2 del documento).
 */
fun createIncidentReportHttpClient(
    engine: HttpClientEngine,
    isDebug: Boolean = true
): HttpClient {
    return HttpClient(engine) {
        install(ContentNegotiation) {
            json(Json {
                isLenient = true
                ignoreUnknownKeys = true
                coerceInputValues = true
            })
        }

        install(Logging) {
            level = if (isDebug) LogLevel.ALL else LogLevel.NONE
        }

        defaultRequest {
            url(NetworkConstants.MOBILE_BASE_URL)
            header(NetworkConstants.MOBILE_APP_API_KEY_HEADER, NetworkConstants.MOBILE_APP_API_KEY)
        }
    }
}
