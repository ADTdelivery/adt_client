package com.adt.adtclient.core.platform

/**
 * Platform-specific actions: clipboard, phone dialer, WhatsApp, image pick/take, download.
 * Implemented per platform (Android: Context-based, iOS: UIKit).
 */
interface PlatformActions {
    fun copyToClipboard(text: String, label: String = "copied")
    fun openDialer(phone: String)
    // `message` opcional: mensaje prellenado en el chat de WhatsApp (usado por
    // el módulo "Beneficios" — cada servicio tiene su propio mensaje). Sin
    // mensaje, se comporta igual que antes (chat vacío).
    fun openWhatsApp(phone: String, message: String? = null, onNotInstalled: () -> Unit)

    // Image picking / camera — platform should invoke native picker/camera and return a local uri/path
    fun pickImage(onResult: (String?) -> Unit)
    fun takePhoto(onResult: (String?) -> Unit)

    // Video picking / capture — same contract as pickImage/takePhoto (local uri/path or null).
    // Used by the incident-report flow to attach video evidence (TipoMultimedia.VIDEO).
    fun pickVideo(onResult: (String?) -> Unit)
    fun takeVideo(onResult: (String?) -> Unit)

    // Delegates to the platform's own sound recorder app (no in-app mic UI/permission needed
    // here — the external recorder owns that). Used to attach audio evidence (TipoMultimedia.AUDIO).
    fun recordAudio(onResult: (String?) -> Unit)

    // Fallback for recordAudio: pick an existing audio file instead of recording a
    // new one. Many devices/emulators have no sound-recorder app installed.
    fun pickAudio(onResult: (String?) -> Unit)

    // Duration in whole seconds for a local audio/video file; null if unknown or not applicable
    // (e.g. photos). Used to fill MultimediaAdjunto.duracionSegundos for video/audio attachments.
    fun getMediaDurationSeconds(pathOrUri: String, onResult: (Int?) -> Unit)

    // Extracts a single frame from a local video file as a local image path, for use as a
    // thumbnail preview; null if it couldn't be generated (not applicable to photos/audio).
    fun generateVideoThumbnail(pathOrUri: String, onResult: (String?) -> Unit)

    // Request the platform to download a file from `url`. `fileName` is optional; platform may derive it.
    fun downloadFile(url: String, fileName: String? = null)

    // Show a short message to the user (Toast/Snackbar) on the current platform.
    fun showToast(message: String)

    // Read a file path or content URI and return a base64-encoded content, or null on failure
    fun readFileAsBase64(pathOrUri: String, onResult: (String?) -> Unit)

    // Retrieve the FCM token from the current platform (Firebase)
    fun getFcmToken(onResult: (String?) -> Unit)

    // Open an external URL (browser/market) on the current platform
    fun openUrl(url: String)

    // Native share sheet (Android Intent.ACTION_SEND / iOS UIActivityViewController)
    // — usado por "compartir" en BenefitDetailScreen. Cuerpo por defecto vacío
    // para no obligar a los mocks de PlatformActions ya existentes (@Preview,
    // tests) a implementarlo — solo las implementaciones reales (Android/iOS)
    // lo sobreescriben.
    fun shareText(text: String) {}

    // Abre el flujo de "adt_sell" (módulo :sell, app de ventas/asesores)
    // integrado dentro de este mismo APK. Solo-Android: adt_sell no tiene
    // contraparte iOS, por eso el default no hace nada (iOS no debería
    // mostrar el botón que lo invoca).
    fun openSellApp() {}
}
