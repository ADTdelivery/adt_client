package com.adt.adtclient.core.platform

/**
 * Platform-specific actions: clipboard, phone dialer, WhatsApp, image pick/take, download.
 * Implemented per platform (Android: Context-based, iOS: UIKit).
 */
interface PlatformActions {
    fun copyToClipboard(text: String, label: String = "copied")
    fun openDialer(phone: String)
    fun openWhatsApp(phone: String, onNotInstalled: () -> Unit)

    // Image picking / camera — platform should invoke native picker/camera and return a local uri/path
    fun pickImage(onResult: (String?) -> Unit)
    fun takePhoto(onResult: (String?) -> Unit)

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
}
