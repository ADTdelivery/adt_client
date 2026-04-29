package com.adt.adtclient.core.network

import com.adt.adtclient.core.storage.SessionManager
import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.header
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/**
 * Creates the shared HttpClient with:
 * - JSON content negotiation (kotlinx.serialization)
 * - Logging (BODY in debug, NONE in release)
 * - Device headers (all 8 X-Device-* headers via DeviceInfoProvider)
 * - Auth token injection (Bearer)
 * - Base URL from NetworkConstants
 */
fun createHttpClient(
    engine: io.ktor.client.engine.HttpClientEngine,
    sessionManager: SessionManager,
    deviceInfoProvider: DeviceInfoProvider,
    isDebug: Boolean = true
): HttpClient {
    return HttpClient(engine) {
        install(ContentNegotiation) {
            json(Json {
                prettyPrint = true
                isLenient = true
                ignoreUnknownKeys = true
                coerceInputValues = true
            })
        }

        install(Logging) {
            level = if (isDebug) LogLevel.ALL else LogLevel.NONE
            logger = object : Logger {
                private val tag = "HTTP"
                private val divider = "┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄"

                override fun log(message: String) {
                    // Split multi-line messages for cleaner output
                    message.lines().forEach { line ->
                        when {
                            line.startsWith("REQUEST:") || line.startsWith("METHOD:") ||
                            line.startsWith("RESPONSE:") -> {
                                println("┌── $tag $divider")
                                println("│ $line")
                            }
                            line.startsWith("COMMON HEADERS") || line.startsWith("CONTENT HEADERS") ||
                            line.startsWith("BODY START") -> {
                                println("├── $line")
                            }
                            line.startsWith("BODY END") -> {
                                println("├── $line")
                                println("└── $tag $divider")
                            }
                            line.isNotBlank() -> {
                                println("│ $line")
                            }
                        }
                    }
                }
            }
        }

        defaultRequest {
            url(NetworkConstants.BASE_URL)

            // 1. Inject device headers (before auth)
            deviceInfoProvider.getHeaders(sessionManager).forEach { (key, value) ->
                header(key, value)
            }

            // 2. Inject auth token if available
            val token = sessionManager.getToken()
            if (!token.isNullOrEmpty()) {
                header("Authorization", "Bearer $token")
            }

            // 3. Inject session cookie if available
            val sessionId = sessionManager.getSessionId()
            if (!sessionId.isNullOrEmpty()) {
                header("Cookie", "session_id=$sessionId")
            }
        }
    }
}
