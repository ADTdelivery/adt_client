package com.adt.adtclient.core.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.cookies.HttpCookies
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.plugins.websocket.WebSockets
import kotlin.time.Duration.Companion.seconds

/**
 * Cliente HTTP/WebSocket dedicado al servidor Traccar de rastreo GPS —
 * deliberadamente separado del cliente principal ([createHttpClient]): habla
 * con el host que devuelva `TraccarCredentials.traccarUrl` para CADA
 * vehículo (dinámico, ver API-traccar-credentials.md — no hay un solo host
 * fijo, así que no lleva `defaultRequest { url(...) }`; cada llamada pasa su
 * URL completa), no lleva el Bearer/cookie de sesión del backend de
 * préstamos, y necesita [HttpCookies] habilitado porque el login de Traccar
 * (`POST api/session`) autentica por cookie de sesión (JSESSIONID) — la
 * MISMA instancia de cliente debe usarse para el login y para el WebSocket,
 * si no la cookie nunca llega al handshake.
 * Réplica del par OkHttpProvider.createWebSocket + WebSocketCookieManager de
 * adt_capture, adaptado a Ktor (KMP no tiene OkHttp en iOS).
 */
fun createTraccarHttpClient(
    engine: HttpClientEngine,
    isDebug: Boolean = true
): HttpClient {
    return HttpClient(engine) {
        install(HttpCookies)

        install(WebSockets) {
            pingIntervalMillis = 30.seconds.inWholeMilliseconds
        }

        install(Logging) {
            level = if (isDebug) LogLevel.HEADERS else LogLevel.NONE
        }
    }
}
