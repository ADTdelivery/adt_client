package com.adt.adtclient.core.platform

/**
 * Platform-specific actions: clipboard, phone dialer, WhatsApp.
 * Implemented per platform (Android: Context-based, iOS: UIKit).
 */
interface PlatformActions {
    fun copyToClipboard(text: String, label: String = "copied")
    fun openDialer(phone: String)
    fun openWhatsApp(phone: String, onNotInstalled: () -> Unit)

    // Request the platform to download a file from `url`. `fileName` is optional; platform may derive it.
    fun downloadFile(url: String, fileName: String? = null)

    // Show a short message to the user (Toast/Snackbar) on the current platform.
    fun showToast(message: String)
}
