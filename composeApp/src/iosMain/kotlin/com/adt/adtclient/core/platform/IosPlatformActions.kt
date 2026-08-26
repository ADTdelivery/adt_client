package com.adt.adtclient.core.platform

import io.ktor.http.encodeURLParameter
import platform.Foundation.NSURL
import platform.Foundation.NSTimer
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.UIAlertController
import platform.UIKit.UIAlertControllerStyleAlert
import platform.UIKit.UIViewController
import platform.UIKit.UIPasteboard

class IosPlatformActions : PlatformActions {

    override fun copyToClipboard(text: String, label: String) {
        UIPasteboard.generalPasteboard.string = text
    }

    override fun openDialer(phone: String) {
        val url = NSURL.URLWithString("tel:$phone") ?: return
        UIApplication.sharedApplication.openURL(url)
    }

    override fun openUrl(url: String) {
        val nsUrl = NSURL.URLWithString(url) ?: return
        UIApplication.sharedApplication.openURL(nsUrl)
    }

    override fun openWhatsApp(phone: String, message: String?, onNotInstalled: () -> Unit) {
        val clean = phone.replace("+", "").replace(" ", "")
        val urlString = if (message.isNullOrBlank()) {
            "https://wa.me/$clean"
        } else {
            "https://wa.me/$clean?text=${message.encodeURLParameter()}"
        }
        val url = NSURL.URLWithString(urlString) ?: return
        val waUrl = NSURL.URLWithString("whatsapp://")
        if (waUrl != null && UIApplication.sharedApplication.canOpenURL(waUrl)) {
            UIApplication.sharedApplication.openURL(url)
        } else {
            onNotInstalled()
        }
    }

    override fun pickImage(onResult: (String?) -> Unit) {
        // TODO: implement with UIImagePickerController via platform-specific bridge. For now simulate
        onResult(null)
    }

    override fun takePhoto(onResult: (String?) -> Unit) {
        // TODO: implement with UIImagePickerController camera capture. For now simulate
        onResult(null)
    }

    override fun pickVideo(onResult: (String?) -> Unit) {
        // TODO: implement with PHPickerViewController (video). For now simulate
        onResult(null)
    }

    override fun takeVideo(onResult: (String?) -> Unit) {
        // TODO: implement with UIImagePickerController camera capture (movie). For now simulate
        onResult(null)
    }

    override fun recordAudio(onResult: (String?) -> Unit) {
        // TODO: implement with AVAudioRecorder + a minimal record UI. For now simulate
        onResult(null)
    }

    override fun pickAudio(onResult: (String?) -> Unit) {
        // TODO: implement with PHPickerViewController / UIDocumentPickerViewController. For now simulate
        onResult(null)
    }

    override fun getMediaDurationSeconds(pathOrUri: String, onResult: (Int?) -> Unit) {
        // TODO: implement with AVURLAsset.duration. For now unknown.
        onResult(null)
    }

    override fun generateVideoThumbnail(pathOrUri: String, onResult: (String?) -> Unit) {
        // TODO: implement with AVAssetImageGenerator. For now no thumbnail.
        onResult(null)
    }

    override fun downloadFile(url: String, fileName: String?) {
        val nsUrl = NSURL.URLWithString(url) ?: return
        UIApplication.sharedApplication.openURL(nsUrl)
    }

    override fun showToast(message: String) {
        try {
            val alert = UIAlertController.alertControllerWithTitle(null, message, UIAlertControllerStyleAlert)
            val root = UIApplication.sharedApplication.keyWindow?.rootViewController
            val presenter: UIViewController? = root ?: UIApplication.sharedApplication.delegate?.window?.rootViewController

            presenter?.presentViewController(alert, true, null)

            // Dismiss after 1.5 seconds
            NSTimer.scheduledTimerWithTimeInterval(1.5, false) { _ ->
                alert.dismissViewControllerAnimated(true, null)
            }
        } catch (_: Throwable) {
            // no-op if presentation fails
        }
    }

    override fun readFileAsBase64(pathOrUri: String, onResult: (String?) -> Unit) {
        // TODO: implement iOS native file reading. For now return null
        onResult(null)
    }

    override fun getFcmToken(onResult: (String?) -> Unit) {
        // TODO: implement with [FIRMessaging messaging].FCMToken
        onResult(null)
    }

    override fun shareText(text: String) {
        try {
            val activityVC = UIActivityViewController(activityItems = listOf(text), applicationActivities = null)
            val root = UIApplication.sharedApplication.keyWindow?.rootViewController
            val presenter: UIViewController? = root ?: UIApplication.sharedApplication.delegate?.window?.rootViewController
            presenter?.presentViewController(activityVC, true, null)
        } catch (_: Throwable) {
            // no-op if presentation fails
        }
    }
}
