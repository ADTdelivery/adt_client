package com.adt.adtclient.domain.util

/**
 * `PlatformActions.pickImage/takePhoto` devuelven una ruta/uri local, no un
 * mimeType — pero el paso 2 del flujo de reportes de incidentes
 * (app-logica-movil-kmp.md, secc. 3) lo necesita explícitamente para pedir la
 * URL de subida. Se infiere por extensión, con JPEG como default razonable
 * ya que es lo único que hoy produce la cámara/galería de la app.
 */
object MimeTypeGuesser {
    fun guess(pathOrName: String): String {
        val extension = pathOrName.substringAfterLast('.', "").lowercase()
        return when (extension) {
            "jpg", "jpeg" -> "image/jpeg"
            "png" -> "image/png"
            "webp" -> "image/webp"
            "heic" -> "image/heic"
            "mp4" -> "video/mp4"
            "mov" -> "video/quicktime"
            "3gp" -> "video/3gpp"
            "m4a" -> "audio/mp4"
            "aac" -> "audio/aac"
            "mp3" -> "audio/mpeg"
            else -> "image/jpeg"
        }
    }
}
