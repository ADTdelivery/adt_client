package com.adt.adtclient.core.platform

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

/**
 * Puente entre [PlatformActions.readFileAsBase64] (callback) y el mundo
 * suspend, compartido por el repositorio de reportes de incidentes (para
 * subir a S3) y su ViewModel de creación (para conocer `tamanoBytes` al
 * armar el adjunto). Único lugar que decodifica el base64 a bytes crudos.
 *
 * `withContext(Dispatchers.Default)`: `AndroidPlatformActions.readFileAsBase64`
 * lee el archivo completo y lo codifica a base64 de forma síncrona en el
 * hilo que la llama, sin cambiar de dispatcher por su cuenta — para un video
 * de varios MB eso trababa el hilo principal (`viewModelScope.launch` usa
 * `Dispatchers.Main.immediate` por defecto), notándose como una transición
 * de pantalla lenta/con saltos justo al llegar desde la cámara. Forzar acá
 * el cambio de hilo es más simple que tocar cada implementación de
 * `PlatformActions.readFileAsBase64` por plataforma. `Dispatchers.IO` no es
 * accesible desde código común en la versión de kotlinx-coroutines que
 * resuelve este proyecto (`internal` en el target iOS) — `Default` sí es
 * público en las tres plataformas y alcanza para sacar el trabajo del hilo
 * principal, que es lo único que hace falta acá.
 */
object MediaBytesReader {
    @OptIn(ExperimentalEncodingApi::class)
    suspend fun readBytes(platformActions: PlatformActions, localPath: String): ByteArray? = withContext(Dispatchers.Default) {
        val base64 = suspendCancellableCoroutine<String?> { cont ->
            platformActions.readFileAsBase64(localPath) { result -> cont.resume(result) }
        } ?: return@withContext null
        runCatching { Base64.Default.decode(base64) }.getOrNull()
    }
}
