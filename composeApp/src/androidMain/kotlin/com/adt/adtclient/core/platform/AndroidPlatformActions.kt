package com.adt.adtclient.core.platform

import android.app.Activity
import android.app.DownloadManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.widget.Toast
import android.util.Base64
import com.google.firebase.messaging.FirebaseMessaging
import java.io.File
import java.io.InputStream

class AndroidPlatformActions(
    private val context: Context,
    private val isDebug: Boolean
) : PlatformActions {

    override fun copyToClipboard(text: String, label: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    override fun openDialer(phone: String) {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    override fun openWhatsApp(phone: String, onNotInstalled: () -> Unit) {
        val clean = phone.replace("+", "").replace(" ", "")
        val waPackage = "com.whatsapp"
        try {
            context.packageManager.getPackageInfo(waPackage, 0)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse("https://wa.me/$clean")
                setPackage(waPackage)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            onNotInstalled()
        }
    }

    override fun pickImage(onResult: (String?) -> Unit) {
        try {
            PickerProxyActivity.pendingCallback = onResult
            val intent = Intent(context, PickerProxyActivity::class.java).apply {
                putExtra(PickerProxyActivity.EXTRA_MODE, PickerProxyActivity.MODE_PICK)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            showToast("Abrir selector de imágenes...")
            context.startActivity(intent)
        } catch (e: Exception) {
            onResult(null)
            showToast("No se pudo abrir la galería: ${e.message}")
        }
    }

    override fun takePhoto(onResult: (String?) -> Unit) {
        try {
            PickerProxyActivity.pendingCallback = onResult
            val intent = Intent(context, PickerProxyActivity::class.java).apply {
                putExtra(PickerProxyActivity.EXTRA_MODE, PickerProxyActivity.MODE_TAKE)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            showToast("Abrir cámara (PickerProxyActivity)...")
            context.startActivity(intent)
        } catch (e: Exception) {
            onResult(null)
            showToast("No se pudo abrir la cámara: ${e.message}")
        }
    }

    override fun downloadFile(url: String, fileName: String?) {
        try {
            val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            val uri = Uri.parse(url)
            val request = DownloadManager.Request(uri)
                .setAllowedOverMetered(true)
                .setAllowedOverRoaming(true)
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName ?: uri.lastPathSegment ?: "downloaded_file")

            dm.enqueue(request)
            showToast("Descarga iniciada")
        } catch (_: Exception) {
            showToast("No se pudo iniciar la descarga")
        }
    }

    override fun showToast(message: String) {
        if (isDebug) {
//            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    override fun readFileAsBase64(pathOrUri: String, onResult: (String?) -> Unit) {
        try {
            val uri = Uri.parse(pathOrUri)
            val input: InputStream? = if (uri.scheme == "content") {
                context.contentResolver.openInputStream(uri)
            } else if (uri.scheme == "file") {
                val file = File(uri.path ?: "")
                file.inputStream()
            } else if (uri.scheme == "http" || uri.scheme == "https") {
                // not supported here
                null
            } else {
                // assume file path
                val file = File(pathOrUri)
                file.inputStream()
            }

            if (input == null) {
                onResult(null)
                return
            }

            val bytes = input.readBytes()
            input.close()
            val base64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
            onResult(base64)
        } catch (e: Exception) {
            e.printStackTrace()
            onResult(null)
        }
    }

    override fun getFcmToken(onResult: (String?) -> Unit) {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (!task.isSuccessful) {
                onResult(null)
                return@addOnCompleteListener
            }
            onResult(task.result)
        }
    }

    override fun openUrl(url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } catch (e: Exception) {
            showToast("No se pudo abrir el enlace")
        }
    }
}
