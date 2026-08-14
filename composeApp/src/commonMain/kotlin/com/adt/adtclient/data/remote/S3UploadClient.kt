package com.adt.adtclient.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.client.engine.HttpClientEngine

/** Resultado de un PUT a S3 — `mensaje` solo se llena cuando `exito` es false, para diagnóstico. */
data class S3UploadOutcome(val exito: Boolean, val mensaje: String? = null)

/**
 * Sube binarios directamente a S3 vía URL pre-firmada (paso 2/secc. 3.2 de
 * app-logica-movil-kmp.md). Usa un HttpClient completamente aparte del
 * cliente principal de la app a propósito: el cliente principal inyecta
 * `Authorization: Bearer ...` y el header X-App-Api-Key en cada request
 * (ver HttpClientFactory) y S3 rechaza un PUT pre-firmado que además trae un
 * header Authorization ("Only one auth mechanism allowed"). Esta clase nunca
 * agrega headers de la app — solo Content-Type y el cuerpo.
 */
class S3UploadClient(engine: HttpClientEngine) {

    private val client = HttpClient(engine) {
        install(Logging) { level = LogLevel.INFO }
        // Sin defaultRequest: nada de baseUrl, auth, cookies ni api key.
    }

    /**
     * Éxito solo con 200/204 de S3 (único criterio válido para incluir el
     * archivo en la confirmación del paso 3, ver secc. 3.3). Antes esto
     * atrapaba cualquier excepción y devolvía `false` sin dejar rastro — un
     * host inalcanzable (p. ej. la URL presignada apunta a una IP vieja del
     * servidor de S3/MinIO) fallaba en silencio y quedaba imposible de
     * diagnosticar sin este log.
     */
    suspend fun uploadPut(presignedUrl: String, bytes: ByteArray, mimeType: String): S3UploadOutcome {
        return try {
            val response: HttpResponse = client.put(presignedUrl) {
                contentType(ContentType.parse(mimeType))
                setBody(bytes)
            }
            if (response.status.isSuccess()) {
                S3UploadOutcome(exito = true)
            } else {
                val body = runCatching { response.bodyAsText() }.getOrDefault("")
                println("[IncidentReport] PUT a S3 respondió ${response.status.value}: $presignedUrl")
                println("[IncidentReport] body de S3: $body")
                S3UploadOutcome(exito = false, mensaje = "S3 respondió ${response.status.value}")
            }
        } catch (e: Exception) {
            // Típicamente: host inalcanzable/IP vieja, timeout, o certificado TLS
            // inválido — la URL presignada la arma el backend, no la app.
            println("[IncidentReport] PUT a S3 no se pudo completar (host inalcanzable/timeout?) url=$presignedUrl error=${e.message}")
            S3UploadOutcome(exito = false, mensaje = "No se pudo conectar al servidor de archivos: ${e.message}")
        }
    }
}
