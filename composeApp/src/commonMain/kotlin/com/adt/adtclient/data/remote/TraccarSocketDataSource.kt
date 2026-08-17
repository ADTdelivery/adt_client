package com.adt.adtclient.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.plugins.websocket.webSocket
import io.ktor.websocket.Frame
import io.ktor.websocket.readText
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.retryWhen

/**
 * Fuente cruda de mensajes del WebSocket de Traccar. Réplica de
 * `TraccarSocketDataSource` + `WebSocketClient` en adt_capture, pero con el
 * cliente WebSocket de Ktor en vez de OkHttp puro (KMP no tiene OkHttp en
 * iOS) — la conexión y las credenciales de sesión son las mismas.
 *
 * `wsUrl` llega dinámico desde `TraccarCredentials.traccarWsUrl` (ver
 * API-traccar-credentials.md) — ya no hay una URL fija por app, cada
 * vehículo puede resolver a un servidor Traccar distinto.
 *
 * `flow { }` en vez de `callbackFlow`: cada colector abre su propia sesión
 * WebSocket (cold flow) y esta se cierra sola cuando el colector cancela —
 * no hace falta un `connect()`/`disconnect()` manual como en el original.
 * `retryWhen` reemplaza el `retryOnConnectionFailure(true)` de OkHttp: si el
 * socket se cae (red, servidor reiniciando), reintenta cada 3s en vez de
 * dejar el mapa muerto para siempre.
 */
class TraccarSocketDataSource(
    private val httpClient: HttpClient
) {
    fun observe(wsUrl: String): Flow<String> = flow {
        httpClient.webSocket(urlString = wsUrl) {
            for (frame in incoming) {
                if (frame is Frame.Text) {
                    emit(frame.readText())
                }
            }
        }
    }.retryWhen { _, _ ->
        delay(3_000)
        true
    }
}
