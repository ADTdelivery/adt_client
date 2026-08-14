package com.adt.adtclient.core.platform

import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

/**
 * Puente entre [PlatformActions.readFileAsBase64] (callback) y el mundo
 * suspend, compartido por el repositorio de reportes de incidentes (para
 * subir a S3) y su ViewModel de creación (para conocer `tamanoBytes` al
 * armar el adjunto). Único lugar que decodifica el base64 a bytes crudos.
 */
object MediaBytesReader {
    @OptIn(ExperimentalEncodingApi::class)
    suspend fun readBytes(platformActions: PlatformActions, localPath: String): ByteArray? {
        val base64 = suspendCancellableCoroutine<String?> { cont ->
            platformActions.readFileAsBase64(localPath) { result -> cont.resume(result) }
        } ?: return null
        return runCatching { Base64.Default.decode(base64) }.getOrNull()
    }
}
